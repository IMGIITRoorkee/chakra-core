package transpiler.format.types

import transpiler.format.types.RawType

abstract class ButtonType(cssClasses: List[String])
    extends RawType(cssClasses) {}

class FloatingButtonType(cssClasses: List[String])
    extends ButtonType(cssClasses) {}
