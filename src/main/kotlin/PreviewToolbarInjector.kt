package com.aspe


import com.intellij.openapi.actionSystem.ActionToolbar
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.actionSystem.impl.ActionToolbarImpl
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.util.ui.UIUtil
import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.event.ContainerEvent
import javax.swing.JComponent

class PreviewToolbarInjector(
    private val myAction: AnAction
) : FileEditorManagerListener {

    private val logger = thisLogger()
    override fun fileOpened(source: FileEditorManager, file: VirtualFile) {
        logger.info("[elf-smirk] fileOpened: ${file.name}")
        val editorComponent = source.getSelectedEditor(file)?.component ?: run {
            logger.warn("[elf-smirk] No selected editor component for ${file.name}")
            return
        }

        ApplicationManager.getApplication().invokeLater {
            injectIntoExistingToolbars(editorComponent)
        }

        Toolkit.getDefaultToolkit().addAWTEventListener({ event ->
            val containerEvent = event as? ContainerEvent ?: return@addAWTEventListener
            if (containerEvent.id == ContainerEvent.COMPONENT_ADDED) {
                val child = containerEvent.child as? JComponent ?: return@addAWTEventListener
                if (UIUtil.isAncestor(editorComponent, child)) {
                    ApplicationManager.getApplication().invokeLater {
                        injectIntoExistingToolbars(child)
                    }
                }
            }
        }, AWTEvent.CONTAINER_EVENT_MASK)
    }

    private fun injectIntoExistingToolbars(root: JComponent) {
        val toolbars = UIUtil.findComponentsOfType(root, ActionToolbarImpl::class.java)
        logger.info("[elf-smirk] Found ${toolbars.size} ActionToolbarImpl(s) under ${root.javaClass.name}")

        for (toolbar in toolbars) {
            val parentClass = toolbar.component.parent?.javaClass?.name ?: "<no-parent>"
            val groupType = toolbar.actionGroup.javaClass.name
            logger.info("[elf-smirk] Toolbar place='${toolbar.place}', parent='$parentClass', group='$groupType'")

            if (parentClass.contains("SceneView")) {
                val group = toolbar.actionGroup as? DefaultActionGroup
                if (group == null) {
                    logger.warn("[elf-smirk] ActionGroup is not DefaultActionGroup: $groupType")
                    continue
                }
                if (!group.containsAction(myAction)) {
                    group.add(myAction)
                    toolbar.updateActionsImmediately()
                    logger.info("[elf-smirk] Added action. containsAction=${group.containsAction(myAction)}")
                } else {
                    logger.info("[elf-smirk] Action already present in group")
                }
            }
        }
    }
}