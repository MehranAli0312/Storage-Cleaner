package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * How far a finding is allowed to go beyond what was actually measured.
 *
 * [HIGH] is reserved for a reading that matches the complaint on its own — free storage under
 * a gigabyte, a battery at 40 °C, no working connection. [POSSIBLE] is a proxy: it correlates
 * with the complaint but does not prove it. [INFO] states something the device cannot tell us,
 * usually a missing permission or a measurement Android does not expose at all.
 */
enum class FixMyPhoneConfidence {
    HIGH,
    POSSIBLE,
    INFO,
}
