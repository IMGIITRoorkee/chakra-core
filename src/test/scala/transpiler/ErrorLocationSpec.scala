package transpiler

import java.io.{ByteArrayOutputStream, PrintStream}
import java.nio.file.Files

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.{CustomException, XMLTree}
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter, JSONConfig, SpecUtils}

class ErrorLocationSpec extends AnyFlatSpec with Matchers {

  JSONConfig.createConfig("components.json")

  private val good = """<TypographyText type="intro-text">ok</TypographyText>"""
  private val bad = """<TypographyText type="intro">bad</TypographyText>"""
  private val reason = "Invalid typography type found - intro"

  private def page(body: String) = s"""<HTML><Head title="t"/><Body>$body</Body></HTML>"""

  private def errorIn(xml: String): String = {
    ioWriter.clear()
    SpecUtils.reset()
    (the[CustomException] thrownBy Main.render(
      XMLTree.fromString(xml).generateCompleteSpec()
    )).oneLine
  }

  "A render error" should "name the path and the text of the failing component" in {
    errorIn(page(s"<FlexBox>$good</FlexBox><FlexBox>$good$bad</FlexBox>")) shouldEqual
      s"""HTML > Body > FlexBox[2] > TypographyText[2] ("bad"): $reason"""
  }

  it should "leave out the number of an only child" in {
    errorIn(page(s"<FlexBox>$bad</FlexBox>")) shouldEqual
      s"""HTML > Body > FlexBox > TypographyText ("bad"): $reason"""
  }

  it should "name the tab a failing content is in" in {
    val tabs = Seq(good, bad).map(text => s"<Tab>Title<Content>$text</Content></Tab>").mkString
    errorIn(page(s"<TabContainer>$tabs</TabContainer>")) shouldEqual
      s"""HTML > Body > TabContainer > Tab[2] > Content > TypographyText ("bad"): $reason"""
    errorIn(page("<TabContainer><Tab>Empty</Tab></TabContainer>")) shouldEqual
      """HTML > Body > TabContainer > Tab ("Empty"): <Tab> needs at least 1 child, found 0"""
  }

  it should "name a component inside each card and container that writes its children itself" in {
    val info = s"<Info>$good$bad</Info>"
    val at = "TypographyText[2] (\"bad\")"
    for {
      (xml, path) <- Seq(
        s"<QuoteCard>$good$bad${good * 3}</QuoteCard>" -> s"QuoteCard > $at",
        s"<ContactCard>$good$bad${good * 6}</ContactCard>" -> s"ContactCard > $at",
        s"<CompleteInfoCard>$good$bad$good</CompleteInfoCard>" -> s"CompleteInfoCard > $at",
        s"<FacultyCard>$good$info</FacultyCard>" -> s"FacultyCard > Info > $at",
        s"<HalfWidthContainer>$good$bad</HalfWidthContainer>" -> s"HalfWidthContainer > $at",
        s"""<MenuItem link="/a.html">$good<MenuItem link="/b.html">$bad</MenuItem></MenuItem>""" ->
          "MenuItem > MenuItem > TypographyText (\"bad\")"
      )
    } errorIn(page(xml)) shouldEqual s"HTML > Body > $path: $reason"
  }

  "A parse error" should "name the path of the failing component" in {
    val list = """<BulletedList data-icon="nope"><ListItem/></BulletedList>"""
    errorIn(page(s"<FlexBox/><FlexBox><FlexBox>$list</FlexBox></FlexBox>")) shouldEqual
      "HTML > Body > FlexBox[2] > FlexBox > BulletedList: Bulleted List contains undefined Icon"
    errorIn(page("<FlexBox/><FlexBox><Nope>text</Nope></FlexBox>")) shouldEqual
      """HTML > Body > FlexBox[2] > Nope ("text"): Component Not implemented in the transpiler! Nope"""
  }

  "An error in the menu data" should "name the menu" in {
    val menu = java.util.Base64.getEncoder.encodeToString("""[{"A": "not a map"}]""".getBytes)
    ioWriter.clear()
    SpecUtils.reset()
    val tree = XMLTree.fromString(page("<FlexBox/><Menu/>"))
    val error = the[CustomException] thrownBy Main.render(tree.generateCompleteSpec(menu))
    error.oneLine should startWith("HTML > Body > Menu: ")
  }

  "An error in XML that a component builds itself" should "name that component" in {
    val outer = XMLTree.fromString(page("<FlexBox/>")).generateCompleteSpec().location
    val inner = XMLTree.fromString(s"<FlexBox>$good</FlexBox>").generateCompleteSpec().location
    val error = the[CustomException] thrownBy CustomException.locate(outer) {
      CustomException.locate(inner)(throw CustomException("broken"))
    }
    error.oneLine shouldEqual "HTML: broken"
  }

  "The text of a component" should "be cut after a word, on one line" in {
    val long = "Admissions to the M.Tech programme are open until the end of the month"
    errorIn(page(s"<Nope>$long</Nope>")) should startWith(
      """HTML > Body > Nope ("Admissions to the M.Tech programme are..."): """
    )
    errorIn(page(s"<Nope>${"क" * 60}</Nope>")) should startWith(
      s"""HTML > Body > Nope ("${"क" * 40}..."): """
    )
    errorIn(page("<Nope>two&#10;lines&#x2028;here</Nope>")) should startWith(
      """HTML > Body > Nope ("two lines here"): """
    )
  }

  it should "leave out base64" in {
    errorIn(page("""<Nope><Content isBase64="true">aGVsbG8=</Content></Nope>""")) should startWith(
      "HTML > Body > Nope: "
    )
  }

  private def run(xml: String): (Int, String) = {
    ioWriter.clear()
    SpecUtils.reset()
    val file = Files.createTempFile("page", ".xml")
    val err = new ByteArrayOutputStream
    try {
      Files.write(file, xml.getBytes("UTF-8"))
      val args = Array("-i", file.toString, "-c", "components.json", "-m", "", "-o", s"$file.html")
      val exitCode = Main.run(args, new PrintStream(err, true, "UTF-8"))
      val output = err.toString("UTF-8").replace("\r\n", "\n")
      (exitCode, output)
    } finally {
      Files.deleteIfExists(file)
      Files.deleteIfExists(file.resolveSibling(s"${file.getFileName}.html"))
    }
  }

  "The transpiler" should "print one line and exit with 1 when a page has an error" in {
    run(page("""<TypographyText type="a&#10;b">प्रवेश</TypographyText>""")) shouldEqual
      ((1, s"""HTML > Body > TypographyText ("प्रवेश"): Invalid typography type found - a b\n"""))
  }

  it should "exit with 0 and print no error for a good page" in {
    run(page(good)) shouldEqual ((0, ""))
  }

  it should "not hide an unexpected error" in {
    an[org.xml.sax.SAXParseException] should be thrownBy run("<HTML>")
  }
}
