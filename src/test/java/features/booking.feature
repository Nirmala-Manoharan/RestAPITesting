Feature: Validate booking features
  Scenario Outline: User login with valid credentials
    Given User must be registered with <username> and <password>
    When  call post API
    Then  Verify that response has token key
    Examples:
            | username | password      |
            | "admin"  | "password123" |

  Scenario Outline: Create a new booking
    Given User has booking details <firstname>, <lastname>, <totalprice>, <depositpaid>, <checkin>, <checkout>, <additionalneeds>
    When User has been booking room with given details
    Then Validate statuscode and other fields
    Examples:
          | firstname | lastname | totalprice | depositpaid | checkin      | checkout     | additionalneeds |
          | "tara"    | "smith"  | 1300       | "true"      | "2025-01-01" | "2025-01-10" | "Breakfast"     |

  Scenario: Get booking details by id
    Given User must register booking
    When Get details of booking by id
    Then Validate booking details

  Scenario: Get booking details for invalid booking id
    Given User should not do booking
    When Get details of booking for invalid booking id
    Then Validate statuscode as 404

  Scenario: Update user details
    Given Update user details for booked room
    When update user details checkout, additionalneeds
    Then validate details are updated properly

  Scenario: Update partial user details
    Given Update partial user details for booked room
    When update deposit paid using partial update api
    Then Validate api call is succeed and depoist paid got updated

  Scenario: Delete booking
    Given User must be register booking
    When User delete booking
    Then Validate api call is succeed