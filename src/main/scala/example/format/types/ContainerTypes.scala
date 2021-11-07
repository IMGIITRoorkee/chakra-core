package example.format.types

abstract class ContainerType() extends RawType {}

class FullWidthContainerType() extends ContainerType {

  override def writeHtml(): Unit = {
    /*
      This would be changed to string writing util once done
     */
    println("""
    <div width=100% height=400px class=full-width-container>
    </div>
    """)
  }

}
