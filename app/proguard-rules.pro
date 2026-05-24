# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keepattributes SourceFile,LineNumberTable        # Keep file names and line numbers.
-keep public class * extends java.lang.Exception  # Optional: Keep custom exceptions.

-dontwarn com.sergius.admob.data.interstitial.IInterstitialAdManager
-dontwarn com.sergius.admob.data.di.AdmobDataModuleKt
-dontwarn com.sergius.auth.data.di.AuthModuleKt
-dontwarn com.sergius.auth.presentation.SignInScreenRootKt
-dontwarn com.sergius.auth.presentation.SignInViewModel
-dontwarn com.sergius.auth.presentation.di.FireBaseAuthModuleKt
-dontwarn com.sergius.core.data.di.CoreDataModuleKt
-dontwarn com.sergius.core.database.di.DatabaseModuleKt
-dontwarn com.sergius.core.presentation.designsystem.ThemeKt
-dontwarn com.sergius.exam.presentation.components.BottomNavigationAction$onExamBySubjectClick
-dontwarn com.sergius.exam.presentation.components.BottomNavigationAction$onSettingsClick
-dontwarn com.sergius.exam.presentation.components.BottomNavigationAction$onSimulateExamClick
-dontwarn com.sergius.exam.presentation.components.BottomNavigationAction
-dontwarn com.sergius.exam.presentation.components.ExamsNavigationBarKt
-dontwarn com.sergius.exam.presentation.document.DocumentScreenRootKt
-dontwarn com.sergius.exam.presentation.document.DocumentViewModel
-dontwarn com.sergius.exam.presentation.document.di.DocumentModuleKt
-dontwarn com.sergius.exam.presentation.exam_by_subject.ExamBySubjectRootKt
-dontwarn com.sergius.exam.presentation.exam_by_subject.ExamBySubjectViewModel
-dontwarn com.sergius.exam.presentation.exam_by_subject.di.ExamBySubjectModuleKt
-dontwarn com.sergius.exam.presentation.exam_result.ExamResultRootKt
-dontwarn com.sergius.exam.presentation.exam_result.ExamResultViewModel
-dontwarn com.sergius.exam.presentation.exam_result.di.ExamResultModuleKt
-dontwarn com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewRootKt
-dontwarn com.sergius.exam.presentation.exams_by_subject_overview.ExamsBySubjectOverviewViewModel
-dontwarn com.sergius.exam.presentation.exams_by_subject_overview.di.ExamsBySubjectOverviewModuleKt
-dontwarn com.sergius.exam.presentation.settings.SettingsOverviewRootKt
-dontwarn com.sergius.exam.presentation.settings.SettingsViewModel
-dontwarn com.sergius.exam.presentation.settings.di.SettingsModuleKt
-dontwarn com.sergius.exam.presentation.simulate_exam.SimulateExamRootKt
-dontwarn com.sergius.exam.presentation.simulate_exam.SimulateExamViewModel
-dontwarn com.sergius.exam.presentation.simulate_exam.di.SimulateExamModuleKt
-dontwarn com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewRootKt
-dontwarn com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewViewModel
-dontwarn com.sergius.exam.presentation.simulate_exam_overview.di.SimulateExamOverviewModuleKt
-dontwarn com.sergius.firestore.data.di.FirestoreModuleKt
-dontwarn com.sergius.billing.presentation.di.BillingModuleKt