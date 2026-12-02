package com.met.mainsystem.ui.fees

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityFeePaymentBinding
import com.met.mainsystem.databinding.ItemFeeInstallmentBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class FeePaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFeePaymentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFeePaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        bindInstallment(binding.installmentOne, R.string.fees_installment_1, R.string.fees_registration_fee, R.string.fees_amount_12500, R.string.fees_paid_oct_02, R.string.fees_receipt, R.color.academic_success, null, hideButton = true)
        bindInstallment(binding.installmentTwo, R.string.fees_installment_2, R.string.fees_midsemester_balance, R.string.fees_amount_6000, R.string.fees_active, R.string.fees_due_8_days, R.color.academic_amber, R.string.fees_pay)
        bindInstallment(binding.installmentThree, R.string.fees_installment_3, R.string.fees_exam_clearance, R.string.fees_amount_4500, R.string.fees_upcoming, R.string.fees_upcoming_date, R.color.academic_muted, null, hideButton = true)
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SERVICES)
    }

    private fun bindInstallment(
        binding: ItemFeeInstallmentBinding,
        titleId: Int,
        subtitleId: Int,
        amountId: Int,
        statusId: Int,
        detailId: Int,
        accentId: Int,
        actionId: Int?,
        hideButton: Boolean = false,
    ) {
        binding.installmentTitle.setText(titleId)
        binding.installmentSubtitle.setText(subtitleId)
        binding.installmentAmount.setText(amountId)
        binding.installmentDetail.setText(detailId)
        binding.installmentAccent.setBackgroundColor(ContextCompat.getColor(this, accentId))
        binding.installmentStatus.visibility = View.VISIBLE
        binding.installmentStatus.setText(statusId)
        binding.installmentStatus.setBackgroundResource(
            when (accentId) {
                R.color.academic_success -> R.drawable.bg_dashboard_icon_green
                R.color.academic_amber -> R.drawable.bg_dashboard_icon_amber
                else -> R.drawable.bg_dashboard_muted
            },
        )
        if (hideButton || actionId == null) {
            binding.buttonPayInstallment.visibility = View.GONE
        } else {
            binding.buttonPayInstallment.setOnClickListener { showMessage(R.string.fees_action_soon) }
        }
        binding.root.setOnClickListener { if (!hideButton) showMessage(R.string.fees_action_soon) }
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonPayRemaining.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonCopyCode.setOnClickListener {
            val clipboard = getSystemService(ClipboardManager::class.java)
            clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.fees_service_code), getString(R.string.fees_service_code_value)))
            showMessage(R.string.fees_copied)
        }
        binding.buttonCards.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonMeeza.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonKiosks.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonBank.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonAddCart.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.scholarshipCard.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonPetition.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.buttonSupport.setOnClickListener { showMessage(R.string.fees_action_soon) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navServices.setOnClickListener { navigate(UniversityServicesActivity::class.java) }
        binding.navLearning.setOnClickListener { navigate(LearningCenterActivity::class.java) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }
}
