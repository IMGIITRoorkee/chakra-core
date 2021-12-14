package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

class DescriptionType(cssClasses: List[String]) extends RawType(cssClasses) {}
