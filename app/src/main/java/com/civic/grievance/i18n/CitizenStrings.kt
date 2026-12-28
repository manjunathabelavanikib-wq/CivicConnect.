package com.civic.grievance.i18n

import com.civic.grievance.complaint.ComplaintCategory
import com.civic.grievance.complaint.ComplaintPriority
import com.civic.grievance.complaint.ComplaintStatus

data class CommonStrings(
    val brandTagline: String,
    val back: String,
    val cancel: String,
    val ok: String,
    val dismiss: String,
    val tryAgain: String,
    val notAvailable: String,
    val live: String,
    val retry: String
)

data class AuthStrings(
    val welcomeBack: String,
    val emailOrMobileLabel: String,
    val passwordLabel: String,
    val forgotPassword: String,
    val loginButton: String,
    val noAccountPrompt: String,
    val signUpLink: String,
    val adminRegistration: String,
    val adminLogin: String,
    val resetEmailSentTitle: String,
    val resetPasswordTitle: String,
    val resetEmailSentBody: String,
    val resetPasswordPrompt: String,
    val emailAddressLabel: String,
    val sendResetLink: String,
    val forgotPasswordQuestion: String,
    val backToLogin: String,
    val enterEmailError: String,
    val validEmailError: String,
    val somethingWentWrong: String,
    val enterEmailAndPasswordError: String,
    val enterEmailOrMobileError: String,
    val enterPasswordError: String,
    val validMobileError: String,
    val authNotConfigured: String,
    val invalidCredentialsError: String,
    val networkError: String,
    val emailAlreadyRegistered: String,
    val accountCreationFailed: String,
    val resetEmailSendFailed: String
)

data class SignUpStrings(
    val createAccountTitle: String,
    val signUpTagline: String,
    val fullNameLabel: String,
    val mobileNumberLabel: String,
    val confirmPasswordLabel: String,
    val show: String,
    val hide: String,
    val acceptTermsText: String,
    val creatingAccountButton: String,
    val createAccountButton: String,
    val alreadyHaveAccount: String,
    val loginLink: String,
    val enterFullNameError: String,
    val enterMobileError: String,
    val createPasswordError: String,
    val passwordLengthError: String,
    val confirmPasswordError: String,
    val passwordsMismatchError: String,
    val acceptTermsError: String
)

data class HomeStrings(
    val smartCityTagline: String,
    val yourLocation: String,
    val findingLocation: String,
    val locationUnavailable: String,
    val locationPermissionCityError: String,
    val locationDetectFailed: String,
    val heroEyebrow: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val reportAnIssueButton: String,
    val civicServices: String,
    val chooseIssueToReport: String,
    val exploreArrow: String,
    val roadDamageTitle: String,
    val roadDamageSubtitle: String,
    val garbageTitle: String,
    val garbageSubtitle: String,
    val waterIssuesTitle: String,
    val waterIssuesSubtitle: String,
    val streetlightsTitle: String,
    val streetlightsSubtitle: String,
    val complaintTrackerTitle: String,
    val complaintTrackerSubtitle: String,
    val trackYourSubmission: String,
    val stayInformedSubtitle: String,
    val footerCitizenBuilt: String,
    val navHome: String,
    val navReport: String,
    val navMyIssues: String,
    val navProfile: String
)

data class ProfileStrings(
    val myProfileTitle: String,
    val manageAccountSubtitle: String,
    val defaultCitizenName: String,
    val citizenAccountBadge: String,
    val accountInformationHeader: String,
    val notLinked: String,
    val languageSectionHeader: String,
    val languagePreferenceSubtitle: String,
    val backToHome: String,
    val logout: String,
    val logoutDialogTitle: String,
    val logoutDialogBody: String
)

data class ReportStrings(
    val backHomeArrow: String,
    val reportEyebrow: String,
    val reportHeroTitle: String,
    val reportHeroSubtitle: String,
    val complaintTitleLabel: String,
    val shortTitleHint: String,
    val descriptionLabel: String,
    val descriptionHint: String,
    val categoryLabel: String,
    val assignedDepartmentPrefix: String,
    val priorityRequiredLabel: String,
    val priorityHelperText: String,
    val photographLabel: String,
    val photographHelperText: String,
    val removePhoto: String,
    val noPhotoSelected: String,
    val gallery: String,
    val camera: String,
    val locationLabel: String,
    val locationHelperText: String,
    val useCurrentLocation: String,
    val addressOrLandmarkHint: String,
    val reviewComplaintButton: String,
    val reviewEyebrow: String,
    val reviewHeroTitle: String,
    val reviewHeroSubtitle: String,
    val submitComplaintButton: String,
    val editDetails: String,
    val submissionCompleteEyebrow: String,
    val submissionCompleteTitle: String,
    val submissionCompleteSubtitle: String,
    val complaintIdHeader: String,
    val savedFallback: String,
    val statusPrefix: String,
    val copyComplaintId: String,
    val copied: String,
    val viewComplaintButton: String,
    val backToHomeLower: String,
    val yourComplaintEyebrow: String,
    val complaintFallbackTitle: String,
    val complaintUnavailable: String,
    val backToComplaintIdButton: String,
    val detailTitle: String,
    val detailDescription: String,
    val detailCategory: String,
    val detailDepartment: String,
    val detailPriority: String,
    val detailStatus: String,
    val detailAddress: String,
    val detailCoordinates: String,
    val detailPhoto: String,
    val detailComplaintId: String,
    val detailSubmitted: String,
    val notSelected: String,
    val notAttached: String,
    val attached: String,
    val notDetected: String,
    val justNow: String,
    val photoLoadFailed: String,
    val cameraPermissionRequired: String,
    val locationPermissionDenied: String,
    val locationPermissionRequired: String,
    val locationUnavailableTryAgain: String,
    val cityDetermineFailed: String,
    val locationFoundAddLandmark: String,
    val completeHighlightedFields: String,
    val signInBeforeSubmitting: String,
    val photoReadFailed: String,
    val complaintSaveFailed: String,
    val complaintSavedNoticePrefix: String,
    val titleEmptyError: String,
    val titleMinLengthError: String,
    val titleMaxLengthError: String,
    val descriptionEmptyError: String,
    val descriptionMinLengthError: String,
    val descriptionMaxLengthError: String,
    val addressEmptyError: String,
    val addressMinLengthError: String,
    val addressMaxLengthError: String,
    val priorityRequiredError: String,
    val photoRequiredError: String
)

data class IssuesStrings(
    val myIssuesTitle: String,
    val myIssuesSubtitle: String,
    val loadComplaintsFailed: String,
    val noComplaintsYet: String,
    val noComplaintsSubtitle: String,
    val unknownId: String,
    val uncategorized: String,
    val noDescription: String,
    val adminResponseAvailable: String,
    val trackArrow: String,
    val dateUnavailable: String
)

data class TrackingStrings(
    val trackComplaintTitle: String,
    val complaintDetailsFallback: String,
    val unableToLoadComplaint: String,
    val loadComplaintDetailsFailed: String,
    val loadHistoryFailed: String,
    val complaintNotFoundTitle: String,
    val complaintNotFoundBody: String,
    val backToMyIssues: String,
    val lastUpdatedPrefix: String,
    val resolutionProgressHeader: String,
    val latestAdminResponseHeader: String,
    val statusTimelineHeader: String,
    val statusTimelineSubtitle: String,
    val showingRecordedTimestamps: String,
    val updatedByAdmin: String,
    val submittedByCitizen: String,
    val complaintSubmittedActor: String,
    val currentBadge: String,
    val complaintDetailsHeader: String,
    val noDescriptionProvided: String,
    val assignedDepartmentLabel: String,
    val unassigned: String,
    val submittedOnLabel: String,
    val locationDetailsHeader: String,
    val viewLocationOnMap: String,
    val beforeResolutionHeader: String,
    val beforeResolutionBadge: String,
    val afterResolutionHeader: String,
    val afterResolutionBadge: String,
    val tapToZoom: String,
    val complaintPhotoLoadFailed: String,
    val generalCategory: String
)

data class DomainStrings(
    val notificationChannelName: String,
    val notificationChannelDescription: String,
    val notificationResolvedTitle: String,
    val notificationResolvedBody: String,
    val statusPending: String,
    val statusInProgress: String,
    val statusResolved: String,
    val priorityCriticalLabel: String,
    val priorityCriticalDesc: String,
    val priorityHighLabel: String,
    val priorityHighDesc: String,
    val priorityMediumLabel: String,
    val priorityMediumDesc: String,
    val priorityLowLabel: String,
    val priorityLowDesc: String,
    val categoryRoadDamage: String,
    val categoryWaterSupply: String,
    val categoryGarbage: String,
    val categoryDrainage: String,
    val categoryStreetlight: String,
    val categoryTrafficSignal: String,
    val categoryPublicSanitation: String,
    val categoryOther: String,
    val deptPublicWorks: String,
    val deptWater: String,
    val deptSanitation: String,
    val deptDrainage: String,
    val deptElectrical: String,
    val deptTraffic: String,
    val deptGeneralAdmin: String
)

data class AiVerificationStrings(
    val aiVerificationHeader: String,
    val aiAnalyzingPhoto: String,
    val aiVerifyPhotoButton: String,
    val aiVerifiedBadge: String,
    val aiNotRelevantBadge: String,
    val aiNeedsReviewBadge: String,
    val aiRelevanceConfidenceLabel: String,
    val aiDetectedIssueLabel: String,
    val aiVisualLabelsHeader: String,
    val aiSuggestedCategoryLabel: String,
    val aiRecommendedPriorityLabel: String,
    val aiConfirmSuggestionsLabel: String,
    val aiConfirmSuggestionsRequiredError: String,
    val aiNotRelevantSubmitBlocked: String,
    val aiNeedsReviewAdminNote: String,
    val aiEnterDescriptionFirst: String,
    val aiModelUnavailableExplanation: String,
    val aiUncertainNightOrCloseUpExplanation: String,
    val aiUncertainAmbiguousExplanation: String,
    val aiRelevantExplanation: String,
    val aiUnrelatedSceneExplanationPrefix: String,
    val aiCategoryMismatchExplanationTemplate: String,
    val aiNoLabelsDetected: String
)

data class CitizenStrings(
    val common: CommonStrings,
    val auth: AuthStrings,
    val signUp: SignUpStrings,
    val home: HomeStrings,
    val profile: ProfileStrings,
    val report: ReportStrings,
    val issues: IssuesStrings,
    val tracking: TrackingStrings,
    val domain: DomainStrings,
    val ai: AiVerificationStrings
) {
    // Common & Brand
    val brandTagline: String get() = common.brandTagline
    val back: String get() = common.back
    val cancel: String get() = common.cancel
    val ok: String get() = common.ok
    val dismiss: String get() = common.dismiss
    val tryAgain: String get() = common.tryAgain
    val notAvailable: String get() = common.notAvailable
    val live: String get() = common.live
    val retry: String get() = common.retry

    // Login & Forgot Password
    val welcomeBack: String get() = auth.welcomeBack
    val emailOrMobileLabel: String get() = auth.emailOrMobileLabel
    val passwordLabel: String get() = auth.passwordLabel
    val forgotPassword: String get() = auth.forgotPassword
    val loginButton: String get() = auth.loginButton
    val noAccountPrompt: String get() = auth.noAccountPrompt
    val signUpLink: String get() = auth.signUpLink
    val adminRegistration: String get() = auth.adminRegistration
    val adminLogin: String get() = auth.adminLogin
    val resetEmailSentTitle: String get() = auth.resetEmailSentTitle
    val resetPasswordTitle: String get() = auth.resetPasswordTitle
    val resetEmailSentBody: String get() = auth.resetEmailSentBody
    val resetPasswordPrompt: String get() = auth.resetPasswordPrompt
    val emailAddressLabel: String get() = auth.emailAddressLabel
    val sendResetLink: String get() = auth.sendResetLink
    val forgotPasswordQuestion: String get() = auth.forgotPasswordQuestion
    val backToLogin: String get() = auth.backToLogin
    val enterEmailError: String get() = auth.enterEmailError
    val validEmailError: String get() = auth.validEmailError
    val somethingWentWrong: String get() = auth.somethingWentWrong
    val enterEmailAndPasswordError: String get() = auth.enterEmailAndPasswordError
    val enterEmailOrMobileError: String get() = auth.enterEmailOrMobileError
    val enterPasswordError: String get() = auth.enterPasswordError
    val validMobileError: String get() = auth.validMobileError
    val authNotConfigured: String get() = auth.authNotConfigured
    val invalidCredentialsError: String get() = auth.invalidCredentialsError
    val networkError: String get() = auth.networkError
    val emailAlreadyRegistered: String get() = auth.emailAlreadyRegistered
    val accountCreationFailed: String get() = auth.accountCreationFailed
    val resetEmailSendFailed: String get() = auth.resetEmailSendFailed

    // Sign Up
    val createAccountTitle: String get() = signUp.createAccountTitle
    val signUpTagline: String get() = signUp.signUpTagline
    val fullNameLabel: String get() = signUp.fullNameLabel
    val mobileNumberLabel: String get() = signUp.mobileNumberLabel
    val confirmPasswordLabel: String get() = signUp.confirmPasswordLabel
    val show: String get() = signUp.show
    val hide: String get() = signUp.hide
    val acceptTermsText: String get() = signUp.acceptTermsText
    val creatingAccountButton: String get() = signUp.creatingAccountButton
    val createAccountButton: String get() = signUp.createAccountButton
    val alreadyHaveAccount: String get() = signUp.alreadyHaveAccount
    val loginLink: String get() = signUp.loginLink
    val enterFullNameError: String get() = signUp.enterFullNameError
    val enterMobileError: String get() = signUp.enterMobileError
    val createPasswordError: String get() = signUp.createPasswordError
    val passwordLengthError: String get() = signUp.passwordLengthError
    val confirmPasswordError: String get() = signUp.confirmPasswordError
    val passwordsMismatchError: String get() = signUp.passwordsMismatchError
    val acceptTermsError: String get() = signUp.acceptTermsError

    // Home
    val smartCityTagline: String get() = home.smartCityTagline
    val yourLocation: String get() = home.yourLocation
    val findingLocation: String get() = home.findingLocation
    val locationUnavailable: String get() = home.locationUnavailable
    val locationPermissionCityError: String get() = home.locationPermissionCityError
    val locationDetectFailed: String get() = home.locationDetectFailed
    val heroEyebrow: String get() = home.heroEyebrow
    val heroTitle: String get() = home.heroTitle
    val heroSubtitle: String get() = home.heroSubtitle
    val reportAnIssueButton: String get() = home.reportAnIssueButton
    val civicServices: String get() = home.civicServices
    val chooseIssueToReport: String get() = home.chooseIssueToReport
    val exploreArrow: String get() = home.exploreArrow
    val roadDamageTitle: String get() = home.roadDamageTitle
    val roadDamageSubtitle: String get() = home.roadDamageSubtitle
    val garbageTitle: String get() = home.garbageTitle
    val garbageSubtitle: String get() = home.garbageSubtitle
    val waterIssuesTitle: String get() = home.waterIssuesTitle
    val waterIssuesSubtitle: String get() = home.waterIssuesSubtitle
    val streetlightsTitle: String get() = home.streetlightsTitle
    val streetlightsSubtitle: String get() = home.streetlightsSubtitle
    val complaintTrackerTitle: String get() = home.complaintTrackerTitle
    val complaintTrackerSubtitle: String get() = home.complaintTrackerSubtitle
    val trackYourSubmission: String get() = home.trackYourSubmission
    val stayInformedSubtitle: String get() = home.stayInformedSubtitle
    val footerCitizenBuilt: String get() = home.footerCitizenBuilt
    val navHome: String get() = home.navHome
    val navReport: String get() = home.navReport
    val navMyIssues: String get() = home.navMyIssues
    val navProfile: String get() = home.navProfile

    // Profile
    val myProfileTitle: String get() = profile.myProfileTitle
    val manageAccountSubtitle: String get() = profile.manageAccountSubtitle
    val defaultCitizenName: String get() = profile.defaultCitizenName
    val citizenAccountBadge: String get() = profile.citizenAccountBadge
    val accountInformationHeader: String get() = profile.accountInformationHeader
    val notLinked: String get() = profile.notLinked
    val languageSectionHeader: String get() = profile.languageSectionHeader
    val languagePreferenceSubtitle: String get() = profile.languagePreferenceSubtitle
    val backToHome: String get() = profile.backToHome
    val logout: String get() = profile.logout
    val logoutDialogTitle: String get() = profile.logoutDialogTitle
    val logoutDialogBody: String get() = profile.logoutDialogBody

    // Report
    val backHomeArrow: String get() = report.backHomeArrow
    val reportEyebrow: String get() = report.reportEyebrow
    val reportHeroTitle: String get() = report.reportHeroTitle
    val reportHeroSubtitle: String get() = report.reportHeroSubtitle
    val complaintTitleLabel: String get() = report.complaintTitleLabel
    val shortTitleHint: String get() = report.shortTitleHint
    val descriptionLabel: String get() = report.descriptionLabel
    val descriptionHint: String get() = report.descriptionHint
    val categoryLabel: String get() = report.categoryLabel
    val assignedDepartmentPrefix: String get() = report.assignedDepartmentPrefix
    val priorityRequiredLabel: String get() = report.priorityRequiredLabel
    val priorityHelperText: String get() = report.priorityHelperText
    val photographLabel: String get() = report.photographLabel
    val photographHelperText: String get() = report.photographHelperText
    val removePhoto: String get() = report.removePhoto
    val noPhotoSelected: String get() = report.noPhotoSelected
    val gallery: String get() = report.gallery
    val camera: String get() = report.camera
    val locationLabel: String get() = report.locationLabel
    val locationHelperText: String get() = report.locationHelperText
    val useCurrentLocation: String get() = report.useCurrentLocation
    val addressOrLandmarkHint: String get() = report.addressOrLandmarkHint
    val reviewComplaintButton: String get() = report.reviewComplaintButton
    val reviewEyebrow: String get() = report.reviewEyebrow
    val reviewHeroTitle: String get() = report.reviewHeroTitle
    val reviewHeroSubtitle: String get() = report.reviewHeroSubtitle
    val submitComplaintButton: String get() = report.submitComplaintButton
    val editDetails: String get() = report.editDetails
    val submissionCompleteEyebrow: String get() = report.submissionCompleteEyebrow
    val submissionCompleteTitle: String get() = report.submissionCompleteTitle
    val submissionCompleteSubtitle: String get() = report.submissionCompleteSubtitle
    val complaintIdHeader: String get() = report.complaintIdHeader
    val savedFallback: String get() = report.savedFallback
    val statusPrefix: String get() = report.statusPrefix
    val copyComplaintId: String get() = report.copyComplaintId
    val copied: String get() = report.copied
    val viewComplaintButton: String get() = report.viewComplaintButton
    val backToHomeLower: String get() = report.backToHomeLower
    val yourComplaintEyebrow: String get() = report.yourComplaintEyebrow
    val complaintFallbackTitle: String get() = report.complaintFallbackTitle
    val complaintUnavailable: String get() = report.complaintUnavailable
    val backToComplaintIdButton: String get() = report.backToComplaintIdButton
    val detailTitle: String get() = report.detailTitle
    val detailDescription: String get() = report.detailDescription
    val detailCategory: String get() = report.detailCategory
    val detailDepartment: String get() = report.detailDepartment
    val detailPriority: String get() = report.detailPriority
    val detailStatus: String get() = report.detailStatus
    val detailAddress: String get() = report.detailAddress
    val detailCoordinates: String get() = report.detailCoordinates
    val detailPhoto: String get() = report.detailPhoto
    val detailComplaintId: String get() = report.detailComplaintId
    val detailSubmitted: String get() = report.detailSubmitted
    val notSelected: String get() = report.notSelected
    val notAttached: String get() = report.notAttached
    val attached: String get() = report.attached
    val notDetected: String get() = report.notDetected
    val justNow: String get() = report.justNow
    val photoLoadFailed: String get() = report.photoLoadFailed
    val cameraPermissionRequired: String get() = report.cameraPermissionRequired
    val locationPermissionDenied: String get() = report.locationPermissionDenied
    val locationPermissionRequired: String get() = report.locationPermissionRequired
    val locationUnavailableTryAgain: String get() = report.locationUnavailableTryAgain
    val cityDetermineFailed: String get() = report.cityDetermineFailed
    val locationFoundAddLandmark: String get() = report.locationFoundAddLandmark
    val completeHighlightedFields: String get() = report.completeHighlightedFields
    val signInBeforeSubmitting: String get() = report.signInBeforeSubmitting
    val photoReadFailed: String get() = report.photoReadFailed
    val complaintSaveFailed: String get() = report.complaintSaveFailed
    val complaintSavedNoticePrefix: String get() = report.complaintSavedNoticePrefix
    val titleEmptyError: String get() = report.titleEmptyError
    val titleMinLengthError: String get() = report.titleMinLengthError
    val titleMaxLengthError: String get() = report.titleMaxLengthError
    val descriptionEmptyError: String get() = report.descriptionEmptyError
    val descriptionMinLengthError: String get() = report.descriptionMinLengthError
    val descriptionMaxLengthError: String get() = report.descriptionMaxLengthError
    val addressEmptyError: String get() = report.addressEmptyError
    val addressMinLengthError: String get() = report.addressMinLengthError
    val addressMaxLengthError: String get() = report.addressMaxLengthError
    val priorityRequiredError: String get() = report.priorityRequiredError
    val photoRequiredError: String get() = report.photoRequiredError

    // My Issues
    val myIssuesTitle: String get() = issues.myIssuesTitle
    val myIssuesSubtitle: String get() = issues.myIssuesSubtitle
    val loadComplaintsFailed: String get() = issues.loadComplaintsFailed
    val noComplaintsYet: String get() = issues.noComplaintsYet
    val noComplaintsSubtitle: String get() = issues.noComplaintsSubtitle
    val unknownId: String get() = issues.unknownId
    val uncategorized: String get() = issues.uncategorized
    val noDescription: String get() = issues.noDescription
    val adminResponseAvailable: String get() = issues.adminResponseAvailable
    val trackArrow: String get() = issues.trackArrow
    val dateUnavailable: String get() = issues.dateUnavailable

    // Tracking
    val trackComplaintTitle: String get() = tracking.trackComplaintTitle
    val complaintDetailsFallback: String get() = tracking.complaintDetailsFallback
    val unableToLoadComplaint: String get() = tracking.unableToLoadComplaint
    val loadComplaintDetailsFailed: String get() = tracking.loadComplaintDetailsFailed
    val loadHistoryFailed: String get() = tracking.loadHistoryFailed
    val complaintNotFoundTitle: String get() = tracking.complaintNotFoundTitle
    val complaintNotFoundBody: String get() = tracking.complaintNotFoundBody
    val backToMyIssues: String get() = tracking.backToMyIssues
    val lastUpdatedPrefix: String get() = tracking.lastUpdatedPrefix
    val resolutionProgressHeader: String get() = tracking.resolutionProgressHeader
    val latestAdminResponseHeader: String get() = tracking.latestAdminResponseHeader
    val statusTimelineHeader: String get() = tracking.statusTimelineHeader
    val statusTimelineSubtitle: String get() = tracking.statusTimelineSubtitle
    val showingRecordedTimestamps: String get() = tracking.showingRecordedTimestamps
    val updatedByAdmin: String get() = tracking.updatedByAdmin
    val submittedByCitizen: String get() = tracking.submittedByCitizen
    val complaintSubmittedActor: String get() = tracking.complaintSubmittedActor
    val currentBadge: String get() = tracking.currentBadge
    val complaintDetailsHeader: String get() = tracking.complaintDetailsHeader
    val noDescriptionProvided: String get() = tracking.noDescriptionProvided
    val assignedDepartmentLabel: String get() = tracking.assignedDepartmentLabel
    val unassigned: String get() = tracking.unassigned
    val submittedOnLabel: String get() = tracking.submittedOnLabel
    val locationDetailsHeader: String get() = tracking.locationDetailsHeader
    val viewLocationOnMap: String get() = tracking.viewLocationOnMap
    val beforeResolutionHeader: String get() = tracking.beforeResolutionHeader
    val beforeResolutionBadge: String get() = tracking.beforeResolutionBadge
    val afterResolutionHeader: String get() = tracking.afterResolutionHeader
    val afterResolutionBadge: String get() = tracking.afterResolutionBadge
    val tapToZoom: String get() = tracking.tapToZoom
    val complaintPhotoLoadFailed: String get() = tracking.complaintPhotoLoadFailed
    val generalCategory: String get() = tracking.generalCategory

    // Notifications & Domain
    val notificationChannelName: String get() = domain.notificationChannelName
    val notificationChannelDescription: String get() = domain.notificationChannelDescription
    val notificationResolvedTitle: String get() = domain.notificationResolvedTitle
    val notificationResolvedBody: String get() = domain.notificationResolvedBody
    val statusPending: String get() = domain.statusPending
    val statusInProgress: String get() = domain.statusInProgress
    val statusResolved: String get() = domain.statusResolved
    val priorityCriticalLabel: String get() = domain.priorityCriticalLabel
    val priorityCriticalDesc: String get() = domain.priorityCriticalDesc
    val priorityHighLabel: String get() = domain.priorityHighLabel
    val priorityHighDesc: String get() = domain.priorityHighDesc
    val priorityMediumLabel: String get() = domain.priorityMediumLabel
    val priorityMediumDesc: String get() = domain.priorityMediumDesc
    val priorityLowLabel: String get() = domain.priorityLowLabel
    val priorityLowDesc: String get() = domain.priorityLowDesc
    val categoryRoadDamage: String get() = domain.categoryRoadDamage
    val categoryWaterSupply: String get() = domain.categoryWaterSupply
    val categoryGarbage: String get() = domain.categoryGarbage
    val categoryDrainage: String get() = domain.categoryDrainage
    val categoryStreetlight: String get() = domain.categoryStreetlight
    val categoryTrafficSignal: String get() = domain.categoryTrafficSignal
    val categoryPublicSanitation: String get() = domain.categoryPublicSanitation
    val categoryOther: String get() = domain.categoryOther
    val deptPublicWorks: String get() = domain.deptPublicWorks
    val deptWater: String get() = domain.deptWater
    val deptSanitation: String get() = domain.deptSanitation
    val deptDrainage: String get() = domain.deptDrainage
    val deptElectrical: String get() = domain.deptElectrical
    val deptTraffic: String get() = domain.deptTraffic
    val deptGeneralAdmin: String get() = domain.deptGeneralAdmin

    // AI Image Relevance Verification
    val aiVerificationHeader: String get() = ai.aiVerificationHeader
    val aiAnalyzingPhoto: String get() = ai.aiAnalyzingPhoto
    val aiVerifyPhotoButton: String get() = ai.aiVerifyPhotoButton
    val aiVerifiedBadge: String get() = ai.aiVerifiedBadge
    val aiNotRelevantBadge: String get() = ai.aiNotRelevantBadge
    val aiNeedsReviewBadge: String get() = ai.aiNeedsReviewBadge
    val aiRelevanceConfidenceLabel: String get() = ai.aiRelevanceConfidenceLabel
    val aiDetectedIssueLabel: String get() = ai.aiDetectedIssueLabel
    val aiVisualLabelsHeader: String get() = ai.aiVisualLabelsHeader
    val aiSuggestedCategoryLabel: String get() = ai.aiSuggestedCategoryLabel
    val aiRecommendedPriorityLabel: String get() = ai.aiRecommendedPriorityLabel
    val aiConfirmSuggestionsLabel: String get() = ai.aiConfirmSuggestionsLabel
    val aiConfirmSuggestionsRequiredError: String get() = ai.aiConfirmSuggestionsRequiredError
    val aiNotRelevantSubmitBlocked: String get() = ai.aiNotRelevantSubmitBlocked
    val aiNeedsReviewAdminNote: String get() = ai.aiNeedsReviewAdminNote
    val aiEnterDescriptionFirst: String get() = ai.aiEnterDescriptionFirst
    val aiModelUnavailableExplanation: String get() = ai.aiModelUnavailableExplanation
    val aiUncertainNightOrCloseUpExplanation: String get() = ai.aiUncertainNightOrCloseUpExplanation
    val aiUncertainAmbiguousExplanation: String get() = ai.aiUncertainAmbiguousExplanation
    val aiRelevantExplanation: String get() = ai.aiRelevantExplanation
    val aiUnrelatedSceneExplanationPrefix: String get() = ai.aiUnrelatedSceneExplanationPrefix
    val aiCategoryMismatchExplanationTemplate: String get() = ai.aiCategoryMismatchExplanationTemplate
    val aiNoLabelsDetected: String get() = ai.aiNoLabelsDetected

    fun statusLabel(rawStatus: String): String {
        return when (rawStatus.ifBlank { ComplaintStatus.PENDING }) {
            ComplaintStatus.PENDING -> statusPending
            ComplaintStatus.IN_PROGRESS -> statusInProgress
            ComplaintStatus.RESOLVED -> statusResolved
            else -> rawStatus
        }
    }

    fun priorityLabel(priority: ComplaintPriority): String {
        return when (priority) {
            ComplaintPriority.CRITICAL -> priorityCriticalLabel
            ComplaintPriority.HIGH -> priorityHighLabel
            ComplaintPriority.MEDIUM -> priorityMediumLabel
            ComplaintPriority.LOW -> priorityLowLabel
        }
    }

    fun priorityDescription(priority: ComplaintPriority): String {
        return when (priority) {
            ComplaintPriority.CRITICAL -> priorityCriticalDesc
            ComplaintPriority.HIGH -> priorityHighDesc
            ComplaintPriority.MEDIUM -> priorityMediumDesc
            ComplaintPriority.LOW -> priorityLowDesc
        }
    }

    fun categoryLabel(category: ComplaintCategory): String {
        return when (category) {
            ComplaintCategory.ROAD_DAMAGE -> categoryRoadDamage
            ComplaintCategory.WATER_SUPPLY -> categoryWaterSupply
            ComplaintCategory.GARBAGE -> categoryGarbage
            ComplaintCategory.DRAINAGE -> categoryDrainage
            ComplaintCategory.STREETLIGHT -> categoryStreetlight
            ComplaintCategory.TRAFFIC_SIGNAL -> categoryTrafficSignal
            ComplaintCategory.PUBLIC_SANITATION -> categoryPublicSanitation
            ComplaintCategory.OTHER -> categoryOther
        }
    }

    fun categoryLabelFromRaw(rawCategory: String): String {
        if (rawCategory.isBlank()) return uncategorized
        return categoryLabel(ComplaintCategory.fromLabel(rawCategory))
    }

    fun departmentLabel(rawDepartment: String): String {
        return when (rawDepartment.trim()) {
            ComplaintCategory.ROAD_DAMAGE.department -> deptPublicWorks
            ComplaintCategory.WATER_SUPPLY.department -> deptWater
            ComplaintCategory.GARBAGE.department -> deptSanitation
            ComplaintCategory.DRAINAGE.department -> deptDrainage
            ComplaintCategory.STREETLIGHT.department -> deptElectrical
            ComplaintCategory.TRAFFIC_SIGNAL.department -> deptTraffic
            ComplaintCategory.OTHER.department -> deptGeneralAdmin
            "" -> unassigned
            else -> rawDepartment
        }
    }
}

val EnglishCitizenStrings = CitizenStrings(
    common = CommonStrings(
        brandTagline = "Your city. Your voice. Your future.",
        back = "Back",
        cancel = "Cancel",
        ok = "OK",
        dismiss = "Dismiss",
        tryAgain = "Try again",
        notAvailable = "Not available",
        live = "LIVE",
        retry = "RETRY"
    ),
    auth = AuthStrings(
        welcomeBack = "Welcome Back!",
        emailOrMobileLabel = "Email or Mobile Number",
        passwordLabel = "Password",
        forgotPassword = "Forgot Password?",
        loginButton = "LOGIN",
        noAccountPrompt = "Don't have an account?",
        signUpLink = "Sign Up",
        adminRegistration = "Admin Registration",
        adminLogin = "Admin Login",
        resetEmailSentTitle = "RESET EMAIL SENT",
        resetPasswordTitle = "RESET PASSWORD",
        resetEmailSentBody = "If this email is registered, Firebase has sent a password reset link. Check your inbox and spam folder.",
        resetPasswordPrompt = "Enter your registered email address.",
        emailAddressLabel = "Email Address",
        sendResetLink = "SEND RESET LINK",
        forgotPasswordQuestion = "Forgot your password?",
        backToLogin = "BACK TO LOGIN",
        enterEmailError = "Please enter your email address.",
        validEmailError = "Please enter a valid email address.",
        somethingWentWrong = "Something went wrong.",
        enterEmailAndPasswordError = "Please enter your email/mobile number and password.",
        enterEmailOrMobileError = "Please enter your email or mobile number.",
        enterPasswordError = "Please enter your password.",
        validMobileError = "Please enter a valid 10-digit mobile number.",
        authNotConfigured = "Authentication is not configured yet. Add google-services.json to connect Firebase.",
        invalidCredentialsError = "Invalid email/mobile number or password.",
        networkError = "Network error. Please check your connection and try again.",
        emailAlreadyRegistered = "This email is already registered.",
        accountCreationFailed = "Account creation failed. Please try again.",
        resetEmailSendFailed = "Could not send the reset email. Please try again."
    ),
    signUp = SignUpStrings(
        createAccountTitle = "Create Account",
        signUpTagline = "Join your city. Make your voice count.",
        fullNameLabel = "Full Name",
        mobileNumberLabel = "Mobile Number",
        confirmPasswordLabel = "Confirm Password",
        show = "Show",
        hide = "Hide",
        acceptTermsText = "I accept the Terms and Conditions",
        creatingAccountButton = "CREATING ACCOUNT...",
        createAccountButton = "CREATE ACCOUNT",
        alreadyHaveAccount = "Already have an account?",
        loginLink = "Login",
        enterFullNameError = "Please enter your full name.",
        enterMobileError = "Please enter your mobile number.",
        createPasswordError = "Please create a password.",
        passwordLengthError = "Password must be at least 6 characters.",
        confirmPasswordError = "Please confirm your password.",
        passwordsMismatchError = "Passwords do not match.",
        acceptTermsError = "Please accept the Terms and Conditions."
    ),
    home = HomeStrings(
        smartCityTagline = "SMART CITY  SMART CITIZENS",
        yourLocation = "YOUR LOCATION",
        findingLocation = "Finding your location...",
        locationUnavailable = "Location unavailable",
        locationPermissionCityError = "Location permission is required to show your city.",
        locationDetectFailed = "Could not detect your location.",
        heroEyebrow = "THE FUTURE IS IN OUR HANDS",
        heroTitle = "Build a smarter\ncity, together.",
        heroSubtitle = "Report problems. Create change.\nMake every street better.",
        reportAnIssueButton = "+  REPORT AN ISSUE",
        civicServices = "Civic Services",
        chooseIssueToReport = "Choose an issue to report",
        exploreArrow = "EXPLORE  ->",
        roadDamageTitle = "Road Damage",
        roadDamageSubtitle = "Roads & potholes",
        garbageTitle = "Garbage",
        garbageSubtitle = "Waste management",
        waterIssuesTitle = "Water Issues",
        waterIssuesSubtitle = "Leaks & drainage",
        streetlightsTitle = "Streetlights",
        streetlightsSubtitle = "Public lighting",
        complaintTrackerTitle = "Complaint Tracker",
        complaintTrackerSubtitle = "Your reports, all in one place",
        trackYourSubmission = "TRACK YOUR SUBMISSION",
        stayInformedSubtitle = "Stay informed from submission to resolution.",
        footerCitizenBuilt = "POWERED BY CITIZENS  |  BUILT FOR BETTER CITIES",
        navHome = "Home",
        navReport = "Report",
        navMyIssues = "My Issues",
        navProfile = "Profile"
    ),
    profile = ProfileStrings(
        myProfileTitle = "My Profile",
        manageAccountSubtitle = "Manage your account",
        defaultCitizenName = "CivicConnect User",
        citizenAccountBadge = "Citizen Account",
        accountInformationHeader = "ACCOUNT INFORMATION",
        notLinked = "Not linked",
        languageSectionHeader = "LANGUAGE",
        languagePreferenceSubtitle = "Choose your preferred app language",
        backToHome = "Back to Home",
        logout = "Logout",
        logoutDialogTitle = "Log Out",
        logoutDialogBody = "Are you sure you want to log out?"
    ),
    report = ReportStrings(
        backHomeArrow = "←  Home",
        reportEyebrow = "REPORT A CIVIC PROBLEM",
        reportHeroTitle = "Tell the city\nwhat needs help.",
        reportHeroSubtitle = "Add a photo and location so the right department can act.",
        complaintTitleLabel = "Complaint title",
        shortTitleHint = "Short title",
        descriptionLabel = "Description",
        descriptionHint = "What is happening?",
        categoryLabel = "Category",
        assignedDepartmentPrefix = "Assigned department:",
        priorityRequiredLabel = "Priority *",
        priorityHelperText = "Select how urgent this issue is so teams can triage it.",
        photographLabel = "Photograph *",
        photographHelperText = "Required. A photo helps the department verify the problem.",
        removePhoto = "Remove photo",
        noPhotoSelected = "No photo selected",
        gallery = "Gallery",
        camera = "Camera",
        locationLabel = "Location",
        locationHelperText = "Used only to attach this complaint's location.",
        useCurrentLocation = "Use current location",
        addressOrLandmarkHint = "Address or landmark",
        reviewComplaintButton = "REVIEW COMPLAINT",
        reviewEyebrow = "REVIEW BEFORE SUBMITTING",
        reviewHeroTitle = "Check the details.",
        reviewHeroSubtitle = "Nothing is saved until you submit. Status will be Pending.",
        submitComplaintButton = "SUBMIT COMPLAINT",
        editDetails = "Edit details",
        submissionCompleteEyebrow = "SUBMISSION COMPLETE",
        submissionCompleteTitle = "Complaint submitted.",
        submissionCompleteSubtitle = "Keep this ID. You can use it when you ask about this report.",
        complaintIdHeader = "COMPLAINT ID",
        savedFallback = "Saved",
        statusPrefix = "Status:",
        copyComplaintId = "Copy complaint ID",
        copied = "Copied",
        viewComplaintButton = "VIEW COMPLAINT",
        backToHomeLower = "Back to home",
        yourComplaintEyebrow = "YOUR COMPLAINT",
        complaintFallbackTitle = "Complaint",
        complaintUnavailable = "This complaint is no longer available on this screen.",
        backToComplaintIdButton = "BACK TO COMPLAINT ID",
        detailTitle = "Title",
        detailDescription = "Description",
        detailCategory = "Category",
        detailDepartment = "Department",
        detailPriority = "Priority",
        detailStatus = "Status",
        detailAddress = "Address",
        detailCoordinates = "Coordinates",
        detailPhoto = "Photo",
        detailComplaintId = "Complaint ID",
        detailSubmitted = "Submitted",
        notSelected = "Not selected",
        notAttached = "Not attached",
        attached = "Attached",
        notDetected = "Not detected",
        justNow = "Just now",
        photoLoadFailed = "Photo could not be shown.",
        cameraPermissionRequired = "Camera permission is required to take a photo. You can still choose one from the gallery.",
        locationPermissionDenied = "Location permission was denied. Type the address instead.",
        locationPermissionRequired = "Location permission is required. You can type the address instead.",
        locationUnavailableTryAgain = "Current location is unavailable. Turn on location and try again, or type the address.",
        cityDetermineFailed = "Could not determine your city from this location.",
        locationFoundAddLandmark = "Location found. Add the street or landmark if it is missing.",
        completeHighlightedFields = "Please complete the highlighted fields.",
        signInBeforeSubmitting = "Please sign in before submitting a complaint.",
        photoReadFailed = "Could not read the selected photo. Choose it again.",
        complaintSaveFailed = "The complaint could not be saved. Submit again to retry.",
        complaintSavedNoticePrefix = "Your complaint was saved. ID:",
        titleEmptyError = "Enter a complaint title.",
        titleMinLengthError = "Title should be at least 5 characters.",
        titleMaxLengthError = "Title should be 80 characters or less.",
        descriptionEmptyError = "Describe the civic problem.",
        descriptionMinLengthError = "Description should be at least 15 characters.",
        descriptionMaxLengthError = "Description should be 1000 characters or less.",
        addressEmptyError = "Enter the address or detect your location.",
        addressMinLengthError = "Enter a more complete address.",
        addressMaxLengthError = "Address should be 200 characters or less.",
        priorityRequiredError = "Select a priority level for this complaint.",
        photoRequiredError = "Please upload a photo of the reported issue."
    ),
    issues = IssuesStrings(
        myIssuesTitle = "My Issues",
        myIssuesSubtitle = "Complaints from your account",
        loadComplaintsFailed = "Could not load your complaints.",
        noComplaintsYet = "No complaints yet",
        noComplaintsSubtitle = "Reports you submit will appear here with their status.",
        unknownId = "Unknown ID",
        uncategorized = "Uncategorized",
        noDescription = "No description",
        adminResponseAvailable = "Admin response available",
        trackArrow = "Track ->",
        dateUnavailable = "Date unavailable"
    ),
    tracking = TrackingStrings(
        trackComplaintTitle = "Track Complaint",
        complaintDetailsFallback = "Complaint Details",
        unableToLoadComplaint = "Unable to load complaint",
        loadComplaintDetailsFailed = "Could not load complaint details.",
        loadHistoryFailed = "Could not load status history.",
        complaintNotFoundTitle = "Complaint not found",
        complaintNotFoundBody = "This complaint could not be found or you do not have permission to view it.",
        backToMyIssues = "Back to My Issues",
        lastUpdatedPrefix = "Last updated:",
        resolutionProgressHeader = "RESOLUTION PROGRESS",
        latestAdminResponseHeader = "LATEST ADMIN RESPONSE",
        statusTimelineHeader = "STATUS TIMELINE",
        statusTimelineSubtitle = "Every update recorded for this complaint",
        showingRecordedTimestamps = "Showing recorded complaint timestamps.",
        updatedByAdmin = "Updated by Administrator",
        submittedByCitizen = "Submitted by Citizen",
        complaintSubmittedActor = "Complaint Submitted",
        currentBadge = "Current",
        complaintDetailsHeader = "COMPLAINT DETAILS",
        noDescriptionProvided = "No description provided.",
        assignedDepartmentLabel = "Assigned Department",
        unassigned = "Unassigned",
        submittedOnLabel = "Submitted On",
        locationDetailsHeader = "LOCATION DETAILS",
        viewLocationOnMap = "View Location on Map",
        beforeResolutionHeader = "BEFORE RESOLUTION",
        beforeResolutionBadge = "Before Resolution",
        afterResolutionHeader = "AFTER RESOLUTION",
        afterResolutionBadge = "After Resolution",
        tapToZoom = "Tap to zoom",
        complaintPhotoLoadFailed = "Complaint photo could not be loaded.",
        generalCategory = "General"
    ),
    domain = DomainStrings(
        notificationChannelName = "CivicConnect Updates",
        notificationChannelDescription = "Notifications when your submitted complaints are resolved.",
        notificationResolvedTitle = "Complaint Resolved!",
        notificationResolvedBody = "Your complaint has been resolved successfully. Tap to view the complaint details.",
        statusPending = "Pending",
        statusInProgress = "In Progress",
        statusResolved = "Resolved",
        priorityCriticalLabel = "Critical",
        priorityCriticalDesc = "Emergency or immediate danger.",
        priorityHighLabel = "High",
        priorityHighDesc = "Serious problem requiring urgent attention.",
        priorityMediumLabel = "Medium",
        priorityMediumDesc = "Normal complaint.",
        priorityLowLabel = "Low",
        priorityLowDesc = "Minor issue that can wait.",
        categoryRoadDamage = "Road Damage",
        categoryWaterSupply = "Water Supply",
        categoryGarbage = "Garbage",
        categoryDrainage = "Drainage",
        categoryStreetlight = "Streetlight",
        categoryTrafficSignal = "Traffic Signal",
        categoryPublicSanitation = "Public Sanitation",
        categoryOther = "Other",
        deptPublicWorks = "Public Works",
        deptWater = "Water Department",
        deptSanitation = "Sanitation",
        deptDrainage = "Drainage Department",
        deptElectrical = "Electrical",
        deptTraffic = "Traffic",
        deptGeneralAdmin = "General Administration"
    ),
    ai = AiVerificationStrings(
        aiVerificationHeader = "AI IMAGE VERIFICATION",
        aiAnalyzingPhoto = "Analyzing photo and complaint description...",
        aiVerifyPhotoButton = "Verify Photo with AI",
        aiVerifiedBadge = "AI Verified",
        aiNotRelevantBadge = "Not Relevant",
        aiNeedsReviewBadge = "Needs Review",
        aiRelevanceConfidenceLabel = "Relevance Confidence",
        aiDetectedIssueLabel = "Detected Issue",
        aiVisualLabelsHeader = "Detected Visual Labels",
        aiSuggestedCategoryLabel = "Suggested Category",
        aiRecommendedPriorityLabel = "Recommended Priority",
        aiConfirmSuggestionsLabel = "I confirm the selected category and priority",
        aiConfirmSuggestionsRequiredError = "Please confirm the suggested category and priority before continuing.",
        aiNotRelevantSubmitBlocked = "This photo does not match your complaint description. Please upload a more relevant photo.",
        aiNeedsReviewAdminNote = "Marked as Needs Review for manual admin verification.",
        aiEnterDescriptionFirst = "Enter a short title or description so AI can verify the photo.",
        aiModelUnavailableExplanation = "On-device AI model is still downloading or unavailable. Marked as Needs Review for manual admin review.",
        aiUncertainNightOrCloseUpExplanation = "Low-light, night-time, or close-up photo detected. Marked as Needs Review so an admin can inspect it manually.",
        aiUncertainAmbiguousExplanation = "Visual evidence is uncertain. You can upload a clearer photo or continue with Needs Review for manual admin inspection.",
        aiRelevantExplanation = "The uploaded photo visually supports your complaint description.",
        aiUnrelatedSceneExplanationPrefix = "The photo appears to show unrelated content",
        aiCategoryMismatchExplanationTemplate = "Your description indicates %1\$s, but the photo appears to show %2\$s. Please upload a matching photo.",
        aiNoLabelsDetected = "Unclear / low detail"
    )
)

val KannadaCitizenStrings = CitizenStrings(
    common = CommonStrings(
        brandTagline = "ನಿಮ್ಮ ನಗರ. ನಿಮ್ಮ ಧ್ವನಿ. ನಿಮ್ಮ ಭವಿಷ್ಯ.",
        back = "ಹಿಂದೆ",
        cancel = "ರದ್ದುಮಾಡಿ",
        ok = "ಸರಿ",
        dismiss = "ಮುಚ್ಚಿ",
        tryAgain = "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ",
        notAvailable = "ಲಭ್ಯವಿಲ್ಲ",
        live = "ಲೈವ್",
        retry = "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ"
    ),
    auth = AuthStrings(
        welcomeBack = "ಮತ್ತೆ ಸ್ವಾಗತ!",
        emailOrMobileLabel = "ಇಮೇಲ್ ಅಥವಾ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ",
        passwordLabel = "ಪಾಸ್‌ವರ್ಡ್",
        forgotPassword = "ಪಾಸ್‌ವರ್ಡ್ ಮರೆತಿರುವಿರಾ?",
        loginButton = "ಲಾಗ್ ಇನ್",
        noAccountPrompt = "ಖಾತೆ ಇಲ್ಲವೇ?",
        signUpLink = "ಸೈನ್ ಅಪ್",
        adminRegistration = "ನಿರ್ವಾಹಕ ನೋಂದಣಿ",
        adminLogin = "ನಿರ್ವಾಹಕ ಲಾಗಿನ್",
        resetEmailSentTitle = "ರೀಸೆಟ್ ಇಮೇಲ್ ಕಳುಹಿಸಲಾಗಿದೆ",
        resetPasswordTitle = "ಪಾಸ್‌ವರ್ಡ್ ಮರುಹೊಂದಿಸಿ",
        resetEmailSentBody = "ಈ ಇಮೇಲ್ ನೋಂದಾಯಿತವಾಗಿದ್ದರೆ, ಫೈರ್‌ಬೇಸ್ ಪಾಸ್‌ವರ್ಡ್ ಮರುಹೊಂದಿಸುವ ಲಿಂಕ್ ಕಳುಹಿಸಿದೆ. ನಿಮ್ಮ ಇನ್‌ಬಾಕ್ಸ್ ಮತ್ತು ಸ್ಪ್ಯಾಮ್ ಫೋಲ್ಡರ್ ಪರಿಶೀಲಿಸಿ.",
        resetPasswordPrompt = "ನಿಮ್ಮ ನೋಂದಾಯಿತ ಇಮೇಲ್ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.",
        emailAddressLabel = "ಇಮೇಲ್ ವಿಳಾಸ",
        sendResetLink = "ರೀಸೆಟ್ ಲಿಂಕ್ ಕಳುಹಿಸಿ",
        forgotPasswordQuestion = "ನಿಮ್ಮ ಪಾಸ್‌ವರ್ಡ್ ಮರೆತಿರುವಿರಾ?",
        backToLogin = "ಲಾಗಿನ್‌ಗೆ ಹಿಂತಿರುಗಿ",
        enterEmailError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಇಮೇಲ್ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.",
        validEmailError = "ದಯವಿಟ್ಟು ಮಾನ್ಯವಾದ ಇಮೇಲ್ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.",
        somethingWentWrong = "ಏನೋ ತಪ್ಪಾಗಿದೆ.",
        enterEmailAndPasswordError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಇಮೇಲ್/ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಮತ್ತು ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ.",
        enterEmailOrMobileError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಇಮೇಲ್ ಅಥವಾ ಮೊಬೈಲ್ ಸಂಖ್ಯೆಯನ್ನು ನಮೂದಿಸಿ.",
        enterPasswordError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ.",
        validMobileError = "ದಯವಿಟ್ಟು ಮಾನ್ಯವಾದ 10 ಅಂಕಿಯ ಮೊಬೈಲ್ ಸಂಖ್ಯೆಯನ್ನು ನಮೂದಿಸಿ.",
        authNotConfigured = "ದೃಢೀಕರಣ ಇನ್ನೂ ಕಾನ್ಫಿಗರ್ ಆಗಿಲ್ಲ. ಫೈರ್‌ಬೇಸ್ ಸಂಪರ್ಕಿಸಲು google-services.json ಸೇರಿಸಿ.",
        invalidCredentialsError = "ತಪ್ಪಾದ ಇಮೇಲ್/ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಅಥವಾ ಪಾಸ್‌ವರ್ಡ್.",
        networkError = "ನೆಟ್‌ವರ್ಕ್ ದೋಷ. ದಯವಿಟ್ಟು ನಿಮ್ಮ ಸಂಪರ್ಕವನ್ನು ಪರಿಶೀಲಿಸಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        emailAlreadyRegistered = "ಈ ಇಮೇಲ್ ಈಗಾಗಲೇ ನೋಂದಾಯಿತವಾಗಿದೆ.",
        accountCreationFailed = "ಖಾತೆ ರಚನೆ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.",
        resetEmailSendFailed = "ರೀಸೆಟ್ ಇಮೇಲ್ ಕಳುಹಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
    ),
    signUp = SignUpStrings(
        createAccountTitle = "ಖಾತೆ ರಚಿಸಿ",
        signUpTagline = "ನಿಮ್ಮ ನಗರದೊಂದಿಗೆ ಸೇರಿ. ನಿಮ್ಮ ಧ್ವನಿಯನ್ನು ಕೇಳಿಸಿ.",
        fullNameLabel = "ಪೂರ್ಣ ಹೆಸರು",
        mobileNumberLabel = "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ",
        confirmPasswordLabel = "ಪಾಸ್‌ವರ್ಡ್ ದೃಢೀಕರಿಸಿ",
        show = "ತೋರಿಸು",
        hide = "ಮರೆಮಾಡು",
        acceptTermsText = "ನಾನು ನಿಯಮಗಳು ಮತ್ತು ಷರತ್ತುಗಳನ್ನು ಒಪ್ಪುತ್ತೇನೆ",
        creatingAccountButton = "ಖಾತೆ ರಚಿಸಲಾಗುತ್ತಿದೆ...",
        createAccountButton = "ಖಾತೆ ರಚಿಸಿ",
        alreadyHaveAccount = "ಈಗಾಗಲೇ ಖಾತೆ ಇದೆಯೇ?",
        loginLink = "ಲಾಗಿನ್",
        enterFullNameError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪೂರ್ಣ ಹೆಸರನ್ನು ನಮೂದಿಸಿ.",
        enterMobileError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಮೊಬೈಲ್ ಸಂಖ್ಯೆಯನ್ನು ನಮೂದಿಸಿ.",
        createPasswordError = "ದಯವಿಟ್ಟು ಪಾಸ್‌ವರ್ಡ್ ರಚಿಸಿ.",
        passwordLengthError = "ಪಾಸ್‌ವರ್ಡ್ ಕನಿಷ್ಠ 6 ಅಕ್ಷರಗಳನ್ನು ಹೊಂದಿರಬೇಕು.",
        confirmPasswordError = "ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪಾಸ್‌ವರ್ಡ್ ದೃಢೀಕರಿಸಿ.",
        passwordsMismatchError = "ಪಾಸ್‌ವರ್ಡ್‌ಗಳು ಹೊಂದಿಕೆಯಾಗುತ್ತಿಲ್ಲ.",
        acceptTermsError = "ದಯವಿಟ್ಟು ನಿಯಮಗಳು ಮತ್ತು ಷರತ್ತುಗಳನ್ನು ಒಪ್ಪಿಕೊಳ್ಳಿ."
    ),
    home = HomeStrings(
        smartCityTagline = "ಸ್ಮಾರ್ಟ್ ಸಿಟಿ  ಸ್ಮಾರ್ಟ್ ನಾಗರಿಕರು",
        yourLocation = "ನಿಮ್ಮ ಸ್ಥಳ",
        findingLocation = "ನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಹುಡುಕಲಾಗುತ್ತಿದೆ...",
        locationUnavailable = "ಸ್ಥಳ ಲಭ್ಯವಿಲ್ಲ",
        locationPermissionCityError = "ನಿಮ್ಮ ನಗರವನ್ನು ತೋರಿಸಲು ಸ್ಥಳ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.",
        locationDetectFailed = "ನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಪತ್ತೆಹಚ್ಚಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        heroEyebrow = "ಭವಿಷ್ಯ ನಮ್ಮ ಕೈಯಲ್ಲಿದೆ",
        heroTitle = "ಒಟ್ಟಾಗಿ ಸ್ಮಾರ್ಟ್ ನಗರವನ್ನು\nನಿರ್ಮಿಸೋಣ.",
        heroSubtitle = "ಸಮಸ್ಯೆಗಳನ್ನು ವರದಿ ಮಾಡಿ. ಬದಲಾವಣೆ ತನ್ನಿ.\nಪ್ರತಿ ಬೀದಿಯನ್ನು ಉತ್ತಮಗೊಳಿಸಿ.",
        reportAnIssueButton = "+  ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಿ",
        civicServices = "ನಾಗರಿಕ ಸೇವೆಗಳು",
        chooseIssueToReport = "ವರದಿ ಮಾಡಲು ಸಮಸ್ಯೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ",
        exploreArrow = "ನೋಡಿ  ->",
        roadDamageTitle = "ರಸ್ತೆ ಹಾನಿ",
        roadDamageSubtitle = "ರಸ್ತೆಗಳು ಮತ್ತು ಗುಂಡಿಗಳು",
        garbageTitle = "ಕಸ",
        garbageSubtitle = "ತ್ಯಾಜ್ಯ ನಿರ್ವಹಣೆ",
        waterIssuesTitle = "ನೀರಿನ ಸಮಸ್ಯೆಗಳು",
        waterIssuesSubtitle = "ಸೋರಿಕೆ ಮತ್ತು ಒಳಚರಂಡಿ",
        streetlightsTitle = "ಬೀದಿ ದೀಪಗಳು",
        streetlightsSubtitle = "ಸಾರ್ವಜನಿಕ ಬೆಳಕು",
        complaintTrackerTitle = "ದೂರು ಟ್ರ್ಯಾಕರ್",
        complaintTrackerSubtitle = "ನಿಮ್ಮ ಎಲ್ಲಾ ದೂರುಗಳು ಒಂದೇ ಸ್ಥಳದಲ್ಲಿ",
        trackYourSubmission = "ನಿಮ್ಮ ದೂರನ್ನು ಟ್ರ್ಯಾಕ್ ಮಾಡಿ",
        stayInformedSubtitle = "ಸಲ್ಲಿಕೆಯಿಂದ ಪರಿಹಾರದವರೆಗೆ ಮಾಹಿತಿ ಪಡೆಯಿರಿ.",
        footerCitizenBuilt = "ನಾಗರಿಕರಿಂದ ಶಕ್ತಿ  |  ಉತ್ತಮ ನಗರಗಳಿಗಾಗಿ ನಿರ್ಮಿತ",
        navHome = "ಮುಖಪುಟ",
        navReport = "ವರದಿ",
        navMyIssues = "ನನ್ನ ದೂರುಗಳು",
        navProfile = "ಪ್ರೊಫೈಲ್"
    ),
    profile = ProfileStrings(
        myProfileTitle = "ನನ್ನ ಪ್ರೊಫೈಲ್",
        manageAccountSubtitle = "ನಿಮ್ಮ ಖಾತೆಯನ್ನು ನಿರ್ವಹಿಸಿ",
        defaultCitizenName = "ಸಿವಿಕ್‌ಕನೆಕ್ಟ್ ಬಳಕೆದಾರ",
        citizenAccountBadge = "ನಾಗರಿಕ ಖಾತೆ",
        accountInformationHeader = "ಖಾತೆ ಮಾಹಿತಿ",
        notLinked = "ಸಂಪರ್ಕಗೊಂಡಿಲ್ಲ",
        languageSectionHeader = "ಭಾಷೆ",
        languagePreferenceSubtitle = "ನಿಮ್ಮ ಆದ್ಯತೆಯ ಆ್ಯಪ್ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ",
        backToHome = "ಮುಖಪುಟಕ್ಕೆ ಹಿಂತಿರುಗಿ",
        logout = "ಲಾಗ್ ಔಟ್",
        logoutDialogTitle = "ಲಾಗ್ ಔಟ್",
        logoutDialogBody = "ನೀವು ಖಚಿತವಾಗಿ ಲಾಗ್ ಔಟ್ ಮಾಡಲು ಬಯಸುವಿರಾ?"
    ),
    report = ReportStrings(
        backHomeArrow = "←  ಮುಖಪುಟ",
        reportEyebrow = "ನಾಗರಿಕ ಸಮಸ್ಯೆಯನ್ನು ವರದಿ ಮಾಡಿ",
        reportHeroTitle = "ನಗರದಲ್ಲಿ ಏನು ಸಹಾಯ\nಬೇಕಾಗಿದೆ ತಿಳಿಸಿ.",
        reportHeroSubtitle = "ಸೂಕ್ತ ಇಲಾಖೆ ಕ್ರಮ ಕೈಗೊಳ್ಳಲು ಫೋಟೋ ಮತ್ತು ಸ್ಥಳವನ್ನು ಸೇರಿಸಿ.",
        complaintTitleLabel = "ದೂರಿನ ಶೀರ್ಷಿಕೆ",
        shortTitleHint = "ಸಣ್ಣ ಶೀರ್ಷಿಕೆ",
        descriptionLabel = "ವಿವರಣೆ",
        descriptionHint = "ಏನಾಗುತ್ತಿದೆ?",
        categoryLabel = "ವರ್ಗ",
        assignedDepartmentPrefix = "ನಿಯೋಜಿತ ಇಲಾಖೆ:",
        priorityRequiredLabel = "ಆದ್ಯತೆ *",
        priorityHelperText = "ತಂಡಗಳು ಆದ್ಯತೆ ನೀಡಲು ಈ ಸಮಸ್ಯೆ ಎಷ್ಟು ತುರ್ತು ಎಂದು ಆಯ್ಕೆಮಾಡಿ.",
        photographLabel = "ಛಾಯಾಚಿತ್ರ *",
        photographHelperText = "ಅಗತ್ಯವಿದೆ. ಫೋಟೋ ಇಲಾಖೆಗೆ ಸಮಸ್ಯೆಯನ್ನು ದೃಢೀಕರಿಸಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ.",
        removePhoto = "ಫೋಟೋ ತೆಗೆದುಹಾಕಿ",
        noPhotoSelected = "ಯಾವುದೇ ಫೋಟೋ ಆಯ್ಕೆಯಾಗಿಲ್ಲ",
        gallery = "ಗ್ಯಾಲರಿ",
        camera = "ಕ್ಯಾಮೆರಾ",
        locationLabel = "ಸ್ಥಳ",
        locationHelperText = "ಈ ದೂರಿನ ಸ್ಥಳವನ್ನು ಲಗತ್ತಿಸಲು ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ.",
        useCurrentLocation = "ಪ್ರಸ್ತುತ ಸ್ಥಳವನ್ನು ಬಳಸಿ",
        addressOrLandmarkHint = "ವಿಳಾಸ ಅಥವಾ ಗುರುತು",
        reviewComplaintButton = "ದೂರನ್ನು ಪರಿಶೀಲಿಸಿ",
        reviewEyebrow = "ಸಲ್ಲಿಸುವ ಮೊದಲು ಪರಿಶೀಲಿಸಿ",
        reviewHeroTitle = "ವಿವರಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.",
        reviewHeroSubtitle = "ನೀವು ಸಲ್ಲಿಸುವವರೆಗೆ ಏನೂ ಉಳಿಸಲಾಗುವುದಿಲ್ಲ. ಸ್ಥಿತಿ ಬಾಕಿ ಇದೆ ಆಗಿರುತ್ತದೆ.",
        submitComplaintButton = "ಸಲ್ಲಿಸಿ",
        editDetails = "ವಿವರಗಳನ್ನು ತಿದ್ದುಪಡಿ ಮಾಡಿ",
        submissionCompleteEyebrow = "ಸಲ್ಲಿಕೆ ಪೂರ್ಣಗೊಂಡಿದೆ",
        submissionCompleteTitle = "ದೂರು ಸಲ್ಲಿಸಲಾಗಿದೆ.",
        submissionCompleteSubtitle = "ಈ ಐಡಿಯನ್ನು ಇಟ್ಟುಕೊಳ್ಳಿ. ಈ ದೂರಿನ ಬಗ್ಗೆ ಕೇಳಲು ಇದನ್ನು ಬಳಸಬಹುದು.",
        complaintIdHeader = "ದೂರು ಐಡಿ",
        savedFallback = "ಉಳಿಸಲಾಗಿದೆ",
        statusPrefix = "ಸ್ಥಿತಿ:",
        copyComplaintId = "ದೂರು ಐಡಿ ನಕಲಿಸಿ",
        copied = "ನಕಲಿಸಲಾಗಿದೆ",
        viewComplaintButton = "ದೂರನ್ನು ವೀಕ್ಷಿಸಿ",
        backToHomeLower = "ಮುಖಪುಟಕ್ಕೆ ಹಿಂತಿರುಗಿ",
        yourComplaintEyebrow = "ನಿಮ್ಮ ದೂರು",
        complaintFallbackTitle = "ದೂರು",
        complaintUnavailable = "ಈ ದೂರು ಇನ್ನು ಮುಂದೆ ಈ ಪರದೆಯಲ್ಲಿ ಲಭ್ಯವಿಲ್ಲ.",
        backToComplaintIdButton = "ದೂರು ಐಡಿಗೆ ಹಿಂತಿರುಗಿ",
        detailTitle = "ಶೀರ್ಷಿಕೆ",
        detailDescription = "ವಿವರಣೆ",
        detailCategory = "ವರ್ಗ",
        detailDepartment = "ಇಲಾಖೆ",
        detailPriority = "ಆದ್ಯತೆ",
        detailStatus = "ಸ್ಥಿತಿ",
        detailAddress = "ವಿಳಾಸ",
        detailCoordinates = "ನಿರ್ದೇಶಾಂಕಗಳು",
        detailPhoto = "ಫೋಟೋ",
        detailComplaintId = "ದೂರು ಐಡಿ",
        detailSubmitted = "ಸಲ್ಲಿಸಿದ ಸಮಯ",
        notSelected = "ಆಯ್ಕೆಯಾಗಿಲ್ಲ",
        notAttached = "ಲಗತ್ತಿಸಲಾಗಿಲ್ಲ",
        attached = "ಲಗತ್ತಿಸಲಾಗಿದೆ",
        notDetected = "ಪತ್ತೆಯಾಗಿಲ್ಲ",
        justNow = "ಈಗಷ್ಟೇ",
        photoLoadFailed = "ಫೋಟೋ ತೋರಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        cameraPermissionRequired = "ಫೋಟೋ ತೆಗೆಯಲು ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ. ನೀವು ಗ್ಯಾಲರಿಯಿಂದಲೂ ಫೋಟೋ ಆಯ್ಕೆ ಮಾಡಬಹುದು.",
        locationPermissionDenied = "ಸ್ಥಳ ಅನುಮತಿ ನಿರಾಕರಿಸಲಾಗಿದೆ. ಬದಲಿಗೆ ವಿಳಾಸವನ್ನು ಟೈಪ್ ಮಾಡಿ.",
        locationPermissionRequired = "ಸ್ಥಳ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ. ನೀವು ಬದಲಿಗೆ ವಿಳಾಸವನ್ನು ಟೈಪ್ ಮಾಡಬಹುದು.",
        locationUnavailableTryAgain = "ಪ್ರಸ್ತುತ ಸ್ಥಳ ಲಭ್ಯವಿಲ್ಲ. ಸ್ಥಳವನ್ನು ಆನ್ ಮಾಡಿ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ, ಅಥವಾ ವಿಳಾಸವನ್ನು ಟೈಪ್ ಮಾಡಿ.",
        cityDetermineFailed = "ಈ ಸ್ಥಳದಿಂದ ನಿಮ್ಮ ನಗರವನ್ನು ನಿರ್ಧರಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        locationFoundAddLandmark = "ಸ್ಥಳ ಕಂಡುಬಂದಿದೆ. ಬೀದಿ ಅಥವಾ ಗುರುತು ಕಾಣೆಯಾಗಿದ್ದರೆ ಸೇರಿಸಿ.",
        completeHighlightedFields = "ದಯವಿಟ್ಟು ಗುರುತಿಸಿದ ಕ್ಷೇತ್ರಗಳನ್ನು ಪೂರ್ಣಗೊಳಿಸಿ.",
        signInBeforeSubmitting = "ದೂರು ಸಲ್ಲಿಸುವ ಮೊದಲು ದಯವಿಟ್ಟು ಸೈನ್ ಇನ್ ಮಾಡಿ.",
        photoReadFailed = "ಆಯ್ಕೆಮಾಡಿದ ಫೋಟೋವನ್ನು ಓದಲಾಗಲಿಲ್ಲ. ಮತ್ತೆ ಆಯ್ಕೆಮಾಡಿ.",
        complaintSaveFailed = "ದೂರನ್ನು ಉಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ. ಮತ್ತೆ ಸಲ್ಲಿಸಿ ಪ್ರಯತ್ನಿಸಿ.",
        complaintSavedNoticePrefix = "ನಿಮ್ಮ ದೂರನ್ನು ಉಳಿಸಲಾಗಿದೆ. ಐಡಿ:",
        titleEmptyError = "ದೂರಿನ ಶೀರ್ಷಿಕೆಯನ್ನು ನಮೂದಿಸಿ.",
        titleMinLengthError = "ಶೀರ್ಷಿಕೆ ಕನಿಷ್ಠ 5 ಅಕ್ಷರಗಳಾಗಿರಬೇಕು.",
        titleMaxLengthError = "ಶೀರ್ಷಿಕೆ 80 ಅಕ್ಷರಗಳು ಅಥವಾ ಅದಕ್ಕಿಂತ ಕಡಿಮೆಯಿರಬೇಕು.",
        descriptionEmptyError = "ನಾಗರಿಕ ಸಮಸ್ಯೆಯನ್ನು ವಿವರಿಸಿ.",
        descriptionMinLengthError = "ವಿವರಣೆ ಕನಿಷ್ಠ 15 ಅಕ್ಷರಗಳಾಗಿರಬೇಕು.",
        descriptionMaxLengthError = "ವಿವರಣೆ 1000 ಅಕ್ಷರಗಳು ಅಥವಾ ಅದಕ್ಕಿಂತ ಕಡಿಮೆಯಿರಬೇಕು.",
        addressEmptyError = "ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ ಅಥವಾ ನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಪತ್ತೆಹಚ್ಚಿ.",
        addressMinLengthError = "ಹೆಚ್ಚು ಪೂರ್ಣ ವಿಳಾಸವನ್ನು ನಮೂದಿಸಿ.",
        addressMaxLengthError = "ವಿಳಾಸ 200 ಅಕ್ಷರಗಳು ಅಥವಾ ಅದಕ್ಕಿಂತ ಕಡಿಮೆಯಿರಬೇಕು.",
        priorityRequiredError = "ಈ ದೂರಿಗಾಗಿ ಆದ್ಯತೆಯ ಮಟ್ಟವನ್ನು ಆಯ್ಕೆಮಾಡಿ.",
        photoRequiredError = "ದಯವಿಟ್ಟು ವರದಿ ಮಾಡಿದ ಸಮಸ್ಯೆಯ ಫೋಟೋವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ."
    ),
    issues = IssuesStrings(
        myIssuesTitle = "ನನ್ನ ದೂರುಗಳು",
        myIssuesSubtitle = "ನಿಮ್ಮ ಖಾತೆಯ ದೂರುಗಳು",
        loadComplaintsFailed = "ನಿಮ್ಮ ದೂರುಗಳನ್ನು ಲೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        noComplaintsYet = "ಇನ್ನೂ ಯಾವುದೇ ದೂರುಗಳಿಲ್ಲ",
        noComplaintsSubtitle = "ನೀವು ಸಲ್ಲಿಸುವ ದೂರುಗಳು ಅವುಗಳ ಸ್ಥಿತಿಯೊಂದಿಗೆ ಇಲ್ಲಿ ಕಾಣಿಸುತ್ತವೆ.",
        unknownId = "ಅಜ್ಞಾತ ಐಡಿ",
        uncategorized = "ವರ್ಗೀಕರಿಸಲಾಗಿಲ್ಲ",
        noDescription = "ವಿವರಣೆ ಇಲ್ಲ",
        adminResponseAvailable = "ನಿರ್ವಾಹಕರ ಪ್ರತಿಕ್ರಿಯೆ ಲಭ್ಯವಿದೆ",
        trackArrow = "ಟ್ರ್ಯಾಕ್ ಮಾಡಿ ->",
        dateUnavailable = "ದಿನಾಂಕ ಲಭ್ಯವಿಲ್ಲ"
    ),
    tracking = TrackingStrings(
        trackComplaintTitle = "ದೂರು ಟ್ರ್ಯಾಕ್ ಮಾಡಿ",
        complaintDetailsFallback = "ದೂರು ವಿವರಗಳು",
        unableToLoadComplaint = "ದೂರನ್ನು ಲೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗುತ್ತಿಲ್ಲ",
        loadComplaintDetailsFailed = "ದೂರು ವಿವರಗಳನ್ನು ಲೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        loadHistoryFailed = "ಸ್ಥಿತಿ ಇತಿಹಾಸವನ್ನು ಲೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        complaintNotFoundTitle = "ದೂರು ಕಂಡುಬಂದಿಲ್ಲ",
        complaintNotFoundBody = "ಈ ದೂರು ಕಂಡುಬಂದಿಲ್ಲ ಅಥವಾ ಅದನ್ನು ವೀಕ್ಷಿಸಲು ನಿಮಗೆ ಅನುಮತಿ ಇಲ್ಲ.",
        backToMyIssues = "ನನ್ನ ದೂರುಗಳಿಗೆ ಹಿಂತಿರುಗಿ",
        lastUpdatedPrefix = "ಕೊನೆಯ ನವೀಕರಣ:",
        resolutionProgressHeader = "ಪರಿಹಾರದ ಪ್ರಗತಿ",
        latestAdminResponseHeader = "ಇತ್ತೀಚಿನ ನಿರ್ವಾಹಕರ ಪ್ರತಿಕ್ರಿಯೆ",
        statusTimelineHeader = "ಸ್ಥಿತಿ ಟೈಮ್‌ಲೈನ್",
        statusTimelineSubtitle = "ಈ ದೂರಿಗಾಗಿ ದಾಖಲಾದ ಪ್ರತಿಯೊಂದು ನವೀಕರಣ",
        showingRecordedTimestamps = "ದಾಖಲಾದ ದೂರು ಸಮಯಗಳನ್ನು ತೋರಿಸಲಾಗುತ್ತಿದೆ.",
        updatedByAdmin = "ನಿರ್ವಾಹಕರಿಂದ ನವೀಕರಿಸಲಾಗಿದೆ",
        submittedByCitizen = "ನಾಗರಿಕರಿಂದ ಸಲ್ಲಿಸಲಾಗಿದೆ",
        complaintSubmittedActor = "ದೂರು ಸಲ್ಲಿಸಲಾಗಿದೆ",
        currentBadge = "ಪ್ರಸ್ತುತ",
        complaintDetailsHeader = "ದೂರು ವಿವರಗಳು",
        noDescriptionProvided = "ಯಾವುದೇ ವಿವರಣೆ ನೀಡಲಾಗಿಲ್ಲ.",
        assignedDepartmentLabel = "ನಿಯೋಜಿತ ಇಲಾಖೆ",
        unassigned = "ನಿಯೋಜಿಸಲಾಗಿಲ್ಲ",
        submittedOnLabel = "ಸಲ್ಲಿಸಿದ ದಿನಾಂಕ",
        locationDetailsHeader = "ಸ್ಥಳ ವಿವರಗಳು",
        viewLocationOnMap = "ನಕ್ಷೆಯಲ್ಲಿ ಸ್ಥಳವನ್ನು ನೋಡಿ",
        beforeResolutionHeader = "ಪರಿಹಾರದ ಮೊದಲು",
        beforeResolutionBadge = "ಪರಿಹಾರದ ಮೊದಲು",
        afterResolutionHeader = "ಪರಿಹಾರದ ನಂತರ",
        afterResolutionBadge = "ಪರಿಹಾರದ ನಂತರ",
        tapToZoom = "ಜೂಮ್ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ",
        complaintPhotoLoadFailed = "ದೂರು ಫೋಟೋವನ್ನು ಲೋಡ್ ಮಾಡಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ.",
        generalCategory = "ಸಾಮಾನ್ಯ"
    ),
    domain = DomainStrings(
        notificationChannelName = "ಸಿವಿಕ್‌ಕನೆಕ್ಟ್ ನವೀಕರಣಗಳು",
        notificationChannelDescription = "ನೀವು ಸಲ್ಲಿಸಿದ ದೂರುಗಳು ಪರಿಹಾರವಾದಾಗ ಬರುವ ಅಧಿಸೂಚನೆಗಳು.",
        notificationResolvedTitle = "ದೂರು ಪರಿಹರಿಸಲಾಗಿದೆ!",
        notificationResolvedBody = "ನಿಮ್ಮ ದೂರನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಪರಿಹರಿಸಲಾಗಿದೆ. ದೂರಿನ ವಿವರಗಳನ್ನು ವೀಕ್ಷಿಸಲು ಟ್ಯಾಪ್ ಮಾಡಿ.",
        statusPending = "ಬಾಕಿ ಇದೆ",
        statusInProgress = "ಪ್ರಗತಿಯಲ್ಲಿದೆ",
        statusResolved = "ಪರಿಹರಿಸಲಾಗಿದೆ",
        priorityCriticalLabel = "ತುರ್ತು",
        priorityCriticalDesc = "ತುರ್ತು ಅಥವಾ ತಕ್ಷಣದ ಅಪಾಯ.",
        priorityHighLabel = "ಹೆಚ್ಚು",
        priorityHighDesc = "ತಕ್ಷಣದ ಗಮನ ಅಗತ್ಯವಿರುವ ಗಂಭೀರ ಸಮಸ್ಯೆ.",
        priorityMediumLabel = "ಮಧ್ಯಮ",
        priorityMediumDesc = "ಸಾಮಾನ್ಯ ದೂರು.",
        priorityLowLabel = "ಕಡಿಮೆ",
        priorityLowDesc = "ಕಾಯಬಹುದಾದ ಸಣ್ಣ ಸಮಸ್ಯೆ.",
        categoryRoadDamage = "ರಸ್ತೆ ಹಾನಿ",
        categoryWaterSupply = "ನೀರು ಸರಬರಾಜು",
        categoryGarbage = "ಕಸ",
        categoryDrainage = "ಒಳಚರಂಡಿ",
        categoryStreetlight = "ಬೀದಿ ದೀಪ",
        categoryTrafficSignal = "ಟ್ರಾಫಿಕ್ ಸಿಗ್ನಲ್",
        categoryPublicSanitation = "ಸಾರ್ವಜನಿಕ ನೈರ್ಮಲ್ಯ",
        categoryOther = "ಇತರೆ",
        deptPublicWorks = "ಲೋಕೋಪಯೋಗಿ ಇಲಾಖೆ",
        deptWater = "ಜಲ ಇಲಾಖೆ",
        deptSanitation = "ನೈರ್ಮಲ್ಯ ಇಲಾಖೆ",
        deptDrainage = "ಒಳಚರಂಡಿ ಇಲಾಖೆ",
        deptElectrical = "ವಿದ್ಯುತ್ ಇಲಾಖೆ",
        deptTraffic = "ಸಂಚಾರ ಇಲಾಖೆ",
        deptGeneralAdmin = "ಸಾಮಾನ್ಯ ಆಡಳಿತ"
    ),
    ai = AiVerificationStrings(
        aiVerificationHeader = "AI ಚಿತ್ರ ಪರಿಶೀಲನೆ",
        aiAnalyzingPhoto = "ಫೋಟೋ ಮತ್ತು ದೂರಿನ ವಿವರಣೆಯನ್ನು ವಿಶ್ಲೇಷಿಸಲಾಗುತ್ತಿದೆ...",
        aiVerifyPhotoButton = "AI ಮೂಲಕ ಫೋಟೋ ಪರಿಶೀಲಿಸಿ",
        aiVerifiedBadge = "AI ದೃಢೀಕರಿಸಲಾಗಿದೆ",
        aiNotRelevantBadge = "ಸಂಬಂಧಿಸಿಲ್ಲ",
        aiNeedsReviewBadge = "ಪರಿಶೀಲನೆ ಅಗತ್ಯವಿದೆ",
        aiRelevanceConfidenceLabel = "ಸಂಬಂಧಿತ ವಿಶ್ವಾಸಾರ್ಹತೆ",
        aiDetectedIssueLabel = "ಪತ್ತೆಯಾದ ಸಮಸ್ಯೆ",
        aiVisualLabelsHeader = "ಪತ್ತೆಯಾದ ದೃಶ್ಯ ಗುರುತುಗಳು",
        aiSuggestedCategoryLabel = "ಸೂಚಿಸಿದ ವರ್ಗ",
        aiRecommendedPriorityLabel = "ಶಿಫಾರಸು ಮಾಡಿದ ಆದ್ಯತೆ",
        aiConfirmSuggestionsLabel = "ಆಯ್ಕೆಮಾಡಿದ ವರ್ಗ ಮತ್ತು ಆದ್ಯತೆಯನ್ನು ನಾನು ದೃಢೀಕರಿಸುತ್ತೇನೆ",
        aiConfirmSuggestionsRequiredError = "ಮುಂದುವರಿಯುವ ಮೊದಲು ದಯವಿಟ್ಟು ಸೂಚಿಸಿದ ವರ್ಗ ಮತ್ತು ಆದ್ಯತೆಯನ್ನು ದೃಢೀಕರಿಸಿ.",
        aiNotRelevantSubmitBlocked = "ಈ ಫೋಟೋ ನಿಮ್ಮ ದೂರಿನ ವಿವರಣೆಗೆ ಹೊಂದಿಕೆಯಾಗುತ್ತಿಲ್ಲ. ದಯವಿಟ್ಟು ಹೆಚ್ಚು ಸಂಬಂಧಿತ ಫೋಟೋವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.",
        aiNeedsReviewAdminNote = "ಹಸ್ತಚಾಲಿತ ನಿರ್ವಾಹಕ ಪರಿಶೀಲನೆಗಾಗಿ 'ಪರಿಶೀಲನೆ ಅಗತ್ಯವಿದೆ' ಎಂದು ಗುರುತಿಸಲಾಗಿದೆ.",
        aiEnterDescriptionFirst = "AI ಫೋಟೋವನ್ನು ಪರಿಶೀಲಿಸಲು ದಯವಿಟ್ಟು ಶೀರ್ಷಿಕೆ ಅಥವಾ ವಿವರಣೆಯನ್ನು ನಮೂದಿಸಿ.",
        aiModelUnavailableExplanation = "ಆನ್-ಡಿವೈಸ್ AI ಮಾದರಿ ಇನ್ನೂ ಡೌನ್‌ಲೋಡ್ ಆಗುತ್ತಿದೆ ಅಥವಾ ಲಭ್ಯವಿಲ್ಲ. ಹಸ್ತಚಾಲಿತ ನಿರ್ವಾಹಕ ಪರಿಶೀಲನೆಗಾಗಿ ಗುರುತಿಸಲಾಗಿದೆ.",
        aiUncertainNightOrCloseUpExplanation = "ಕಡಿಮೆ ಬೆಳಕು, ರಾತ್ರಿ ಸಮಯ ಅಥವಾ ಕ್ಲೋಸ್-ಅಪ್ ಫೋಟೋ ಪತ್ತೆಯಾಗಿದೆ. ನಿರ್ವಾಹಕರು ಪರಿಶೀಲಿಸಲು 'ಪರಿಶೀಲನೆ ಅಗತ್ಯವಿದೆ' ಎಂದು ಗುರುತಿಸಲಾಗಿದೆ.",
        aiUncertainAmbiguousExplanation = "ದೃಶ್ಯ ಸಾಕ್ಷ್ಯ ಅಸ್ಪಷ್ಟವಾಗಿದೆ. ನೀವು ಸ್ಪಷ್ಟವಾದ ಫೋಟೋವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಬಹುದು ಅಥವಾ ಹಸ್ತಚಾಲಿತ ಪರಿಶೀಲನೆಗಾಗಿ ಮುಂದುವರಿಯಬಹುದು.",
        aiRelevantExplanation = "ಅಪ್‌ಲೋಡ್ ಮಾಡಿದ ಫೋಟೋ ನಿಮ್ಮ ದೂರಿನ ವಿವರಣೆಗೆ ದೃಶ್ಯವಾಗಿ ಹೊಂದಿಕೆಯಾಗುತ್ತದೆ.",
        aiUnrelatedSceneExplanationPrefix = "ಈ ಫೋಟೋ ದೂರಿಗೆ ಸಂಬಂಧಿಸದ ದೃಶ್ಯವನ್ನು ತೋರಿಸುತ್ತಿದೆ",
        aiCategoryMismatchExplanationTemplate = "ನಿಮ್ಮ ವಿವರಣೆ %1\$s ಸೂಚಿಸುತ್ತದೆ, ಆದರೆ ಫೋಟೋ %2\$s ತೋರಿಸುತ್ತಿದೆ. ದಯವಿಟ್ಟು ಹೊಂದಿಕೆಯಾಗುವ ಫೋಟೋವನ್ನು ಅಪ್‌ಲೋಡ್ ಮಾಡಿ.",
        aiNoLabelsDetected = "ಅಸ್ಪಷ್ಟ / ಕಡಿಮೆ ವಿವರ"
    )
)
