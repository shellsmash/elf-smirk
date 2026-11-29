package com.aspe


import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class PreviewToolbarStartupActivity : ProjectActivity {

    private val logger = thisLogger();

    override suspend fun execute(project: Project) {
        logger.info("PreviewToolbarStartupActivity started")
        val injector = PreviewToolbarInjector(QuickExportAction())
        project.messageBus
            .connect()
            .subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, injector)
    }
}