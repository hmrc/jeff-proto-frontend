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

package controllers.enquiry

import controllers.actions.{DataRequiredAction, DataRetrievalAction, IdentifierAction}
import controllers.enquiry as enquiryRoutes
import forms.mappings.SelfCertForm
import models.{Mode, NormalMode}
import navigation.Navigator
import pages.{FormalReviewPage, NoticeOfAlterationDatePage, ResponsibleFromDatePage, ScenarioResponsiblePage, SelfCertPage}
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import repositories.SessionRepository
import uk.gov.hmrc.play.bootstrap.frontend.controller.{FrontendBaseController, FrontendController}
import views.html.challenge.FormalReviewView

import javax.inject.Inject
import scala.concurrent.ExecutionContext

class FormalReviewController @Inject()(
                                        identify: IdentifierAction,
                                        view: FormalReviewView,
                                        mcc: MessagesControllerComponents,
                                       getData: DataRetrievalAction,
                                       requireData: DataRequiredAction,
                                       sessionRepository: SessionRepository,
                                       navigator: Navigator,
                                     )
extends FrontendController(mcc) with I18nSupport{

  def onPageLoad(): Action[AnyContent] =
    (identify andThen getData andThen requireData) {
      implicit request =>

        val responsiblePeriod =
          request.userAnswers.get(ScenarioResponsiblePage)

        Ok(view(responsiblePeriod))
    }

  def onContinue(): Action[AnyContent] =
    (identify andThen getData andThen requireData) {
    implicit request =>
      Redirect(navigator.nextPage(FormalReviewPage, NormalMode, request.userAnswers))
    }
}