package transpiler

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.CustomException
import transpiler.format.specs.dynamicComponents.{AlumniList, NoticeList, StudentList}

// Each case throws before the Omniport call, so these need no network.
class ValidationSpec extends AnyFlatSpec with Matchers {

  "NoticeList" should "reject an empty banner-name" in {
    val thrown = the[CustomException] thrownBy NoticeList.parseNode(<NoticeList banner-name=""/>)
    thrown.getMessage should include("Notice List")
  }

  "StudentList" should "reject an empty branch" in {
    val thrown = the[CustomException] thrownBy StudentList.parseNode(<StudentList branch=""/>)
    thrown.getMessage should include("Student List")
  }

  "AlumniList" should "reject an empty branch" in {
    a[CustomException] should be thrownBy AlumniList.parseNode(<AlumniList branch="" year="2024"/>)
  }

  it should "reject an empty year" in {
    val thrown = the[CustomException] thrownBy AlumniList.parseNode(<AlumniList branch="CSE" year=""/>)
    thrown.getMessage should include("Year empty")
  }
}
