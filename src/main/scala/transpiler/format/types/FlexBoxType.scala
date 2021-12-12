package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component}
import transpiler.format.CustomException

class FlexBoxType(cssClasses: List[String]) extends RawType(cssClasses) {}
