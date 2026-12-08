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

package controllers

import base.SpecBase
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.deletion.CheckYourAnswersView
import controllers.deletion.routes as deletionRoutes
import models.UserAnswers


class CheckYourAnswersControllerSpec extends SpecBase {

  "CheckYourAnswers Controller" - {

    "must return OK and the correct view for a GET" in {

      import play.api.libs.json.Json
      import java.time.Instant

      val userAnswers = UserAnswers(
        id = "Int-26f5aa36-b5ce-4a96-927c-9a87fbfcffb3",
        data = Json.obj(
          "propertyDetails" -> Json.obj(
            "id" -> Json.obj(
              "value" -> "9ffbc889-0374-3e96-1ef9-5a0b38857bb8"
            ),
            "collection_authority_ref" -> "273996000100",
            "address" -> Json.obj(
              "full" -> "BUTCHERS TENEMENT FARM IPSTONES EDGE, IPSTONES, STOKE-ON-TRENT, ST10 2LP",
              "first_line" -> "BUTCHERS TENAMENT",
              "postcode" -> "ST10 2LP"
            ),
            "workflow" -> Json.obj(
              "improvement_ind" -> "N"
            )
          ),
          "selfCert" -> Json.obj(
            "value" -> "YES"
          ),
          "scenarioReviewOptions" -> "changesHaveAffectedProperty",
          "deletionOptions" -> "demolished",
          "deletionReason" -> "derelict",
          "uninhabitableDetails" -> "fireDamage",
          "uninhabitablePropertyDate" -> "1992-02-12",
          "lastOccupiedDate" -> "1992-02-12",
          "derelictUninhabitableDetailsPlan" -> "asdfasdf",
          "propertyHabitable" -> "asdf",
          "detailsPlanPlanningApplication" -> "asdf",
          "challengeContactDetails" -> Json.obj(
            "firstName" -> "Akash",
            "lastName" -> "Sagar",
            "emailAddress" -> "akashsagar121@gmail.com",
            "telephoneNumber" -> "07565994655",
            "addressLine1" -> "Flat 17 Westminster House",
            "addressLine2" -> "31-37 Windsor Road",
            "townOrCity" -> "STOKE-ON-TRENT",
            "county" -> "Berkshire",
            "postcode" -> "ST102LP",
            "contactPreferences" -> Json.arr("email")
          )
        ),
        lastUpdated = Instant.parse("2026-12-08T04:29:13.997Z")
      )

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, deletionRoutes.CheckYourAnswersController.onPageLoad().url)

        val result = route(application, request).value

        val view = application.injector.instanceOf[CheckYourAnswersView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(userAnswers)(request, messages(application)).toString
      }
    }
  }
}
