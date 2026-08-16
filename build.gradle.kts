// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    // Definimos os plugins com "apply false" porque eles não devem ser aplicados
    // na raiz, mas sim em cada módulo individual (app, common, etc).

    // Plugins do Android (AGP)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false

    // Plugin do KSP (necessário para o Moshi gerar adaptadores)
    alias(libs.plugins.ksp) apply false
}

// Opcional: Adicione esta tarefa para facilitar a limpeza do projeto
tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}