plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

tasks.register<Exec>("checkContract") {
    group = "verification"
    description = "Runs Ariadna deterministic contract and regression guards (R01-R16)."
    workingDir = rootDir
    commandLine("node", "tools/contract/check-contract.mjs")
}

tasks.register<Exec>("testContractGuards") {
    group = "verification"
    description = "Runs unit tests proving each deterministic contract guard catches regressions."
    workingDir = rootDir
    commandLine("node", "--test", "tools/contract/check-contract.test.mjs")
}
