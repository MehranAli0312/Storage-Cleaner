package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.annotation.SuppressLint
import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryRepository
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.Flow

class BatteryRepositoryImpl(
    private val context: Context,
    private val receiverManager: BatteryReceiverManager
) : BatteryRepository {

    override fun observeBattery():
            Flow<BatteryUiState> {

        return receiverManager
            .observeBattery()
    }

    @SuppressLint("PrivateApi")
    override fun getBatteryCapacity():
            Int {

        try {

            val powerProfileClass =
                Class.forName("com.android.internal.os.PowerProfile")

            val constructor =
                powerProfileClass
                    .getConstructor(
                        Context::class.java
                    )

            val powerProfile =
                constructor.newInstance(
                    context
                )

            val method =
                powerProfileClass.getMethod(
                    "getBatteryCapacity"
                )

            val capacity =
                (method.invoke(
                    powerProfile
                ) as? Double)?.toInt()

            if (capacity != null &&
                capacity > 0
            ) {
                return capacity
            }

        } catch (_: Exception) {
        }

        return 0
    }
}
