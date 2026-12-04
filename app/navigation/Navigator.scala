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

package navigation

import javax.inject.{Inject, Singleton}
import play.api.mvc.Call
import controllers.routes
import controllers.registration.routes as registrationRoutes
import controllers.dashboard.routes as dashboardRoutes
import controllers.enquiry.routes as enquiryRoutes
import controllers.deletion.routes as deletionRoutes
import pages.*
import models.*
import models.deletion.{DeletionOptions, DeletionReason, DeletionReview}

@Singleton
class Navigator @Inject()() {

  private val normalRoutes: Page => UserAnswers => Call = {
    case AddressPage => _ => registrationRoutes.EmailController.onPageLoad(NormalMode)
    case EmailPage => _ => registrationRoutes.ContactNumberController.onPageLoad(NormalMode)
    case ContactNumberPage => _ => registrationRoutes.DoYouHaveASecondaryContactNumberController.onPageLoad(NormalMode)
    case DoYouHaveASecondaryContactNumberPage => userAnswers => if(userAnswers.get(DoYouHaveASecondaryContactNumberPage).get.value) registrationRoutes.MobileNumberController.onPageLoad(NormalMode) else registrationRoutes.DoYouHaveATradingNameController.onPageLoad(NormalMode)
    case MobilePhonePage => _ => registrationRoutes.DoYouHaveATradingNameController.onPageLoad(NormalMode)
    case DoYouHaveATradingNamePage => userAnswers => if(userAnswers.get(DoYouHaveATradingNamePage).get.value) registrationRoutes.TradingNameController.onPageLoad(NormalMode) else registrationRoutes.RegistrationCheckYourAnswersController.onPageLoad()
    case TradingNamePage => _ => registrationRoutes.RegistrationCheckYourAnswersController.onPageLoad()
    case CompleteContactDetailsPage => _ => registrationRoutes.CreateConfirmationController.onPageLoad()
    case UpdateTelephoneNumberPage => _ => dashboardRoutes.HomeController.onPageLoad()
    case UpdateEmailPage => _ => dashboardRoutes.HomeController.onPageLoad()
    case PropertyDetailsPage => _ => routes.SelfCertController.onPageLoad(NormalMode)
    case BandReviewReasonPage => _ => enquiryRoutes.DocumentsToUploadController.onPageLoad(NormalMode)
    case SelfCertPage => userAnswers => if(userAnswers.get(SelfCertPage).get.value.matches("NO") ) routes.NoLiableController.onPageLoad() else enquiryRoutes.BandReviewController.onPageLoad()
    case ChallengeContactDetailsPage => _ => enquiryRoutes.CheckYourAnswersController.onPageLoad()
    case DeletionOptionsPage => userAnswers => deletionOptionsRoute(userAnswers)
    case DeletionReasonPage => userAnswers => deletionReasonRoute(userAnswers)
    case NoticeOfAlterationDatePage => userAnswers => enquiryRoutes.BandReviewReasonController.onPageLoad(NormalMode)
    case FormalReviewPage => userAnswers => if (userAnswers.get(ScenarioResponsiblePage).contains("moreThanSixMonths")) enquiryRoutes.NoticeOfAlterationDateController.onPageLoad(NormalMode)  else enquiryRoutes.ResponsibleFromDateController.onPageLoad(NormalMode)
    case _ => _ => routes.IndexController.onPageLoad()
  }


  private val checkRouteMap: Page => UserAnswers => Call = {
    case NoticeOfAlterationDatePage => userAnswers => enquiryRoutes.CheckYourAnswersController.onPageLoad()
    case _ => userAnswers =>
      if (userAnswers.get(DoYouHaveATradingNamePage).exists(_.value)) {
        registrationRoutes.TradingNameController.onPageLoad(CheckMode)
      } else if (userAnswers.get(DoYouHaveASecondaryContactNumberPage).exists(_.value)) {
        registrationRoutes.MobileNumberController.onPageLoad(CheckMode)
      } else {
        registrationRoutes.RegistrationCheckYourAnswersController.onPageLoad()
      }
  }

  def nextPage(page: Page, mode: Mode, userAnswers: UserAnswers): Call = mode match {
    case NormalMode =>
      normalRoutes(page)(userAnswers)
    case CheckMode =>
      checkRouteMap(page)(userAnswers)
  }

  private def deletionOptionsRoute(userAnswers: UserAnswers): Call =
    userAnswers.get(DeletionOptionsPage) match {
      case Some(DeletionOptions.Demolished) =>
        deletionRoutes.DeletionReasonController.onPageLoad(NormalMode)
      case _ =>
        routes.IndexController.onPageLoad()
    }

  private def deletionReasonRoute(userAnswers: UserAnswers): Call =
    userAnswers.get(DeletionReasonPage) match {
      case Some(DeletionReason.Derelict) =>
        deletionRoutes.DeletionReviewController.onPageLoad(DeletionReview.Uninhabitable.toString)
      case _ =>
        routes.IndexController.onPageLoad()
    }
}
