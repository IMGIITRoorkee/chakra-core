package transpiler.format.types

import transpiler.format.specs.Component
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}

class TabType(cssClasses: List[String]) extends RawType(cssClasses) {

  override def write(component: Component): Unit = {
    writeHeader(component)

    ioWriter.inc
    writeText(component.getInnerText)
    ioWriter.dec

    writeFooter()

  }

}
// class ContentsType(cssClasses: List[String]) extends RawType(cssClasses) {}
// class TabType(cssClasses: List[String]) extends RawType(cssClasses) {}
class ContentType(cssClasses: List[String]) extends RawType(cssClasses) {}
