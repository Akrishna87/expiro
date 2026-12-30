package com.akrishna87.expiro

import com.akrishna87.expiro.data.ProductLookup.parseQuantity
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductLookupTest {
    @Test fun quantities() {
        assertEquals(500.0 to "g", parseQuantity("500 g"))
        assertEquals(1.5 to "l", parseQuantity("1,5 L"))
        assertEquals(330.0 to "ml", parseQuantity("33 cl"))
        assertEquals(1000.0 to "g", parseQuantity("1,000 g"))
        assertEquals(1.25 to "kg", parseQuantity("1.250 kg"))
        assertEquals(null to null, parseQuantity("12 pieces"))
    }
}
