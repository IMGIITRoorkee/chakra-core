package transpiler.format.types

import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.{ParentNodeComponent, Component, NumberedCard}
import transpiler.format.CustomException

abstract class CardType(cssClasses: List[String])
    extends RawType(cssClasses) {}

class NumberedCardType(cssClasses: List[String])
    extends CardType(cssClasses) {

        override def write(
            component: Component,
        ): Unit = {
            
            writeHeader(component)

            ioWriter.inc
            ioWriter.puts(s"<div class=\"heading\">")
            ioWriter.inc
            ioWriter.puts(s"<div class=\"number\">")
            ioWriter.puts("</div>")
            ioWriter.puts(s"<div class=\"ui numbered-card-title\">")

            component match {
                case numberCardSpec: NumberedCard =>{
                    ioWriter.puts(s"${numberCardSpec.title}")
                    ioWriter.puts("</div>")
                    ioWriter.dec
                    ioWriter.puts("</div>")
                    
                    // Description
                    var child = numberCardSpec.getChildren(0)
                    child.rawType match {
                        case Some(typObj) => typObj.write(child)
                        case None         => throw CustomException("Type Object Not found")
                    }
                }    
            }
            
            
        
            ioWriter.dec
            
            writeFooter()
        }

    }
