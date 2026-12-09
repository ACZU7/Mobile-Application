package com.example.mobileapplication.ui.parking.permit

import com.example.mobileapplication.R
import com.example.mobileapplication.data.model.ResidentPermit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PermitFormTest {
    private val today = LocalDate.of(2026, 12, 6)
    private val valid = PermitForm("cm", "ab12cde", LocalDate.of(2027, 5, 1))

    @Test fun validForm_becomesATidyPermit() =
        assertEquals(ResidentPermit("CM", "", "AB12 CDE", LocalDate.of(2027, 5, 1)), valid.toPermit(today))

    @Test fun emptyForm_hasAnErrorOnEveryField() {
        assertEquals(
            PermitFormErrors(R.string.permit_error_zone, R.string.permit_error_vehicle, R.string.permit_error_expiry),
            PermitForm().errors(today)
        )
        assertNull(PermitForm().toPermit(today))
    }

    @Test fun badValues_areRejected() {
        assertNull(valid.copy(zone = "Zone CM!").toPermit(today))
        assertNull(valid.copy(vehicle = "HELLO").toPermit(today))
        assertNull(valid.copy(expiry = today.minusDays(1)).toPermit(today))
    }

    @Test fun aPermitThatExpiresToday_isAccepted() = assertEquals(today, valid.copy(expiry = today).toPermit(today)?.expiryDate)
}
