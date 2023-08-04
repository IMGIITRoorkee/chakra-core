package transpiler.format.types

import transpiler.format.types.RawType
import transpiler.format.specs.Component
import transpiler.format.specs.ParentNodeComponent
import transpiler.format.CustomException
import transpiler.format.specs.FirstContainer
import transpiler.format.utils.{StringLanguageOutputWriter => ioWriter}
import transpiler.format.specs.dynamicComponents.FacultyProfile

class FacultyProfileType(cssClasses: List[String]) extends RawType(cssClasses) {

  def writeFixedNestedList(): Unit = {
    ioWriter.puts(
      s"""
            <div class="vertical-list">
                <div class="vertical-list-head ui sub-heading" id="researchinterestsd" onclick="content_click(this.id)">Research Interests</div>
                <hr />
                <div class="vertical-list-head ui sub-heading" id="1" onclick="head_click(this.id)">Biosketch</div>
                <div class="vertical-list-nest">
                <div class="ui one-liner-captions" onclick="content_click(this.id)">Educational
                        Details</div>
                <div class="ui one-liner-captions" onclick="content_click(this.id)">Professional
                        Background</div>
              </div>
              <hr />
              <div class="vertical-list-head ui sub-heading" id="2" onclick="head_click(this.id)">Research</div>
              <div class="vertical-list-nest">
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Projects</div>
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Publications</div>
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Patents</div>
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Books</div>
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Collaborations</div>
              </div>
              <hr />
              <div class="vertical-list-head ui sub-heading" id="3" onclick="head_click(this.id)">Honours and Awards
              </div>
              <div class="vertical-list-nest">
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Honors</div>
                  <div class="ui one-liner-captions" onclick="content_click(this.id)">Memberships</div>
              </div>
              <hr />
              <div class="vertical-list-head ui sub-heading" id="4" onclick="head_click(this.id)">Teaching Engagements
              </div>
              <div class="vertical-list-nest">
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Teaching
                        Engagements</div>
              </div>
              <hr />
              <div class="vertical-list-head ui sub-heading" id="5" onclick="head_click(this.id)">Students</div>
              <div class="vertical-list-nest">
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Supervisions</div>
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Associate
                        Scholars</div>
              </div>
              <hr />
              <div class="vertical-list-head ui sub-heading" id="6" onclick="head_click(this.id)">Miscellaneous</div>
              <div class="vertical-list-nest">
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Events</div>
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Visits</div>
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Administrative
                        Positions
                    </div>
                    <div class="ui one-liner-captions" onclick="content_click(this.id)">Miscellaneous</div>
              </div>
          </div>
    """
    )
  }

  override def writeHeader(component: Component): Unit = {}

  override def writeBody(component: Component): Unit = {
    component match {
      case parentNode: ParentNodeComponent => {
        parentNode.getChildren.foreach { child =>
          {
            child.rawType match {
              case Some(firstType: FirstContainerType) => {
                super.writeHeader(parentNode)
                firstType.writeHeader(child)
                writeFixedNestedList()
                ioWriter.inc
                firstType.writeFooter()
              }
              case Some(typObj) => typObj.write(child)
              case None =>
                throw CustomException(
                  s"Type Object Not found for ${child.componentName}"
                )
            }
          }
        }
      }
      case _ =>
        throw new CustomException("Faculty Profile must be a Parent Component")
    }
  }

}
