
plugins {
        id("com.android.application")
            id("org.jetbrains.kotlin.android")
}

android {
        namespace = "com.oldhop.persona3battery"
            compileSdk = 35

                defaultConfig {
                            applicationId = "com.oldhop.persona3battery"
                                    minSdk = 23
                                            targetSdk = 28
                                                    versionCode = 1
                                                            versionName = "1.0"
                }
}

                
