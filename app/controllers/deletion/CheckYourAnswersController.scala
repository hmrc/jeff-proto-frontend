/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.deletion


import connectors.BridgeIntegrationConnector
import controllers.actions.*
import models.dashboard.CodeMeaning
import models.enquiry.{EnquiryProtoData, Proposition, SubmissionRequest}
import models.enquiry.premises.{Information, Premise, Statement}
import models.enquiry.product.ProductContext
import models.enquiry.product.person.{Communications, Person}
import models.enquiry.product.relationship.{Manifestations, Relationships}
import pages.*
import play.api.i18n.Lang.logger
import play.api.i18n.{I18nSupport, Messages, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.deletion.CheckYourAnswersView
import controllers.enquiry.routes as enquiryRoutes
import models.deletion.DeletionOptions

import java.time.format.DateTimeFormatter
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class CheckYourAnswersController @Inject()(
                                       override val messagesApi: MessagesApi,
                                       identify: IdentifierAction,
                                       getData: DataRetrievalAction,
                                       requireData: DataRequiredAction,
                                       val controllerComponents: MessagesControllerComponents,
                                       view: CheckYourAnswersView,
                                       connector: BridgeIntegrationConnector,
                                     ) (
  implicit ec: ExecutionContext
)extends FrontendBaseController with I18nSupport {

  def onPageLoad(): Action[AnyContent] =
    (identify andThen getData andThen requireData) {
      implicit request =>

        Ok(
          view(
            userAnswers = request.userAnswers
          )
        )
    }

  def onSubmit(): Action[AnyContent] =
    (identify andThen getData andThen requireData).async {
      implicit request =>

        val property =
          request.userAnswers.get(PropertyDetailsPage)

        val propertyId =
          property
            .flatMap(_.id)
            .flatMap(_.value)

        val reviewReason =
          request.userAnswers.get(ScenarioReviewOptionsPage)

        val contactDetails =
          request.userAnswers.get(ChallengeContactDetailsPage)

        val submissionRequest =
          SubmissionRequest(
            submissionId = Some("1234555"),
            submission_date = Some("20250701T000000Z"),
            files = Some(
              List(
                EnquiryProtoData(
                  node = Some("node"),
                  mime_type = "mimeType",
                  label = "label",
                  is_pointer = true,
                  pointer = "pointer",
                  data = Some("data")
                )
              )
            ),
            product = Some(
              ProductContext(
                person = Person(
                  communications = Communications(
                    repCapacity = CodeMeaning(None, None),
                    repFirstName = None,
                    repLastName = None,
                    repEmail = None,
                    repTelephoneNumber = None,
                    repContactPreference = None,
                    repContactAddress = None,
                    taxPayerCapacity = CodeMeaning(Some("TXP"), Some("Council Tax Payer")),
                    taxPayerFirstName = contactDetails.map(_.firstName),
                    taxPayerLastName = contactDetails.map(_.lastName),
                    taxPayerEmail = contactDetails.map(_.emailAddress),
                    taxPayerTelephoneNumber = contactDetails.map(_.telephoneNumber),
                    taxPayerContactPreference = contactDetails.map(_.contactPreferences.mkString(",")),
                    taxPayerContactAddress = contactDetails.map { details =>
                      Seq(
                        Some(details.addressLine1),
                        details.addressLine2,
                        Some(details.townOrCity),
                        details.county,
                        Some(details.postcode)
                      ).flatten
                        .map(_.trim)
                        .filter(_.nonEmpty)
                        .mkString(", ")
                    }
                  ),
                  customerCapacity = CodeMeaning(Some("TXP"), Some("Council Tax Payer"))
                ),
                relationship = Relationships(
                  manifestation = Manifestations(
                    artifact_code = "artifactCode",
                    protodata_ptr = Some("protodataPtr")
                  ),
                  `type` = CodeMeaning(None, None),
                  `class` = CodeMeaning(None, None)
                )
              )
            ),
            premises = Some(
              Seq(
                Premise(
                  unique_statutory_ref = "J04",
                  text =
                    s"""{"Question": "${Messages("deletionOptions.heading")}", "Answer": "${Messages(s"deletionOptions.${request.userAnswers.get(DeletionOptionsPage).get}")}"}""",
                  statements = List(
                    Statement(
                      unique_statutory_ref = "S02",
                      text =
                        s"""{"Question": "${Messages("deletionReason.heading")}", "Answer": "${Messages(s"deletionReason.${request.userAnswers.get(DeletionReasonPage).get}")}"}"""
                    ),
                    Statement(
                      unique_statutory_ref = "S01",
                      text =
                        s"""{"Question": "${Messages("uninhabitableDetails.heading")}", "Answer": "${Messages(s"uninhabitableDetails.${request.userAnswers.get(UninhabitableDetailsPage).get}")}"}"""
                    )
                  ),
                  information = List(
                    Information(
                      unique_statutory_ref = "I06",
                      text =
                        s"""{"Question": "${Messages("uninhabitablePropertyDate.heading")}", "Answer": "${Messages(s"${request.userAnswers.get(UninhabitablePropertyDatePage).get.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"))}")}"}"""
                    ),
                    Information(
                      unique_statutory_ref = "I01",
                      text =
                        s"""{"Question": "${Messages("lastOccupiedDate.checkYourAnswersLabel")}", "Answer": "${Messages(s"${request.userAnswers.get(LastOccupiedDatePage).get.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"))}")}"}"""
                    ),
                    Information(
                      unique_statutory_ref = "I07",
                      text =
                        s"""{"Question": "${Messages("derelictUninhabitableDetailsPlan.heading")}", "Answer": "${request.userAnswers.get(DerelictUninhabitableDetailsPlanPage).getOrElse("")}")}"}"""
                    ),
                    Information(
                      unique_statutory_ref = "I08",
                      text =
                        s"""{"Question": "${Messages("propertyHabitable.heading")}", "Answer": "${request.userAnswers.get(PropertyHabitablePage).getOrElse("")}")}"}"""
                    ),
                    Information(
                      unique_statutory_ref = "I09",
                      text =
                        s"""{"Question": "${Messages("detailsPlanPlanningApplication.checkYourAnswersLabel")}", "Answer": "${request.userAnswers.get(DetailsPlanPlanningApplicationPage).getOrElse("")}")}"}"""
                    )
                  )
                )
              )
            ),
            proposition = Some(
              List(
                Proposition(
                  unique_statutory_ref = "",
                  alterations = List.empty
                )
              )
            )
          )

        connector
          .submitEnquiry(submissionRequest)
          .map {
            case true =>
              Redirect(
                enquiryRoutes.EnquirySubmittedController
                  .onPageLoad()
              )

            case false =>
              logger.error(
                s"Bridge Integration failed to submit enquiry " +
                  s"for propertyId: $propertyId"
              )

              Redirect(
                controllers.routes.JourneyRecoveryController
                  .onPageLoad()
              )
          }
          .recover {
            case exception =>
              logger.error(
                s"Bridge Integration threw an exception while " +
                  s"submitting enquiry for propertyId: " +
                  s"$propertyId",
                exception
              )

              Redirect(
                controllers.routes.JourneyRecoveryController
                  .onPageLoad()
              )
          }
    }
}
