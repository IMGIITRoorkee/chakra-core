package transpiler.format.types.dynamicComponents

import transpiler.format.types.RawType
import transpiler.format.specs.Component

class FacultyProfileType(cssClasses : List[String]) extends RawType(cssClasses){

  override def writeHeader(component: Component): Unit = {
  }

  override def writeFooter(): Unit = {
  }
} 