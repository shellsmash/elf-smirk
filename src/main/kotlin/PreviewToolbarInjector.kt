package com.aspe


import androidx.compose.ui.awt.ComposePanel
import com.android.tools.adtui.workbench.WorkBench
import com.android.tools.adtui.workbench.WorkBenchLoadingPanel
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.actionSystem.impl.ActionToolbarImpl
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerEvent
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.ui.ThreeComponentsSplitter
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.components.JBViewport
import com.intellij.ui.dsl.builder.impl.interactiveComponent
import com.intellij.util.ui.UIUtil
import org.jetbrains.jewel.bridge.JewelComposePanelWrapper
import java.awt.AWTEvent
import java.awt.Component
import java.awt.Toolkit
import java.awt.event.ContainerEvent
import javax.swing.JComponent
import javax.swing.JLayeredPane
import javax.swing.JPanel

class PreviewToolbarInjector(
    private val myAction: AnAction
) : FileEditorManagerListener {

    private val logger = thisLogger()
//    override fun fileOpened(source: FileEditorManager, file: VirtualFile) {
//        logger.debug("[elf-smirk] fileOpened: ${file.name}")
//        val editorComponent = source.getSelectedEditor(file)?.component ?: run {
//            logger.warn("[elf-smirk] No selected editor component for ${file.name}")
//            return
//        }
//
//        ApplicationManager.getApplication().invokeLater {
//            injectIntoExistingToolbars(editorComponent)
//        }
//
//        Toolkit.getDefaultToolkit().addAWTEventListener({ event ->
//            val containerEvent = event as? ContainerEvent ?: return@addAWTEventListener
//            if (containerEvent.id == ContainerEvent.COMPONENT_ADDED) {
//                val child = containerEvent.child as? JComponent ?: return@addAWTEventListener
//                if (UIUtil.isAncestor(editorComponent, child)) {
//                    ApplicationManager.getApplication().invokeLater {
//                        injectIntoExistingToolbars(child)
//                    }
//                }
//            }
//        }, AWTEvent.CONTAINER_EVENT_MASK)
//    }

    override fun selectionChanged(event: FileEditorManagerEvent) {
        val editor = event.newEditor ?: return

        ApplicationManager.getApplication().invokeLater {
            injectIntoExistingToolbars(editor.component)
        }

    }

    private fun injectIntoExistingToolbars(root: JComponent) {
//        val toolbars = UIUtil.findComponentsOfType(root, ActionToolbarImpl::class.java)
        val windows = UIUtil.findComponentsOfType(root, JLayeredPane::class.java)
//        logger.debug("[elf-smirk] Found ${toolbars.size} ActionToolbarImpl(s) under ${root.javaClass.name}")

        /**
         * Should use deterministic approach
         *          Get JewelComposePanelWrapper to identify the SceneViewHeaderPanel
         *          add action item t SceneViewHeaderPanel
         *
         * OR
         * Use the build&refresh or preview listener to identify the build status or preview status and add the action button accordingly.
         */


        for (window in windows) {
            if(window::class.java.simpleName.equals("JBLayeredPane")){
                val children = UIUtil.findComponentOfType(window,
                    JBViewport::class.java)
                children?.let {
                    for (child in it.components) {
                        logger.debug("")
                    }
                }

            }

        }

//        for (toolbar in toolbars) {
//            val parentClass = toolbar.component.parent?.javaClass?.name ?: "<no-parent>"
//            val groupType = toolbar.actionGroup.javaClass.name
//            logger.debug("[elf-smirk] Toolbar place='${toolbar.place}', parent='$parentClass', group='$groupType'")
//
//            if (parentClass.contains("SceneView")) {
//                val group = toolbar.actionGroup as? DefaultActionGroup
//                if (group == null) {
//                    logger.warn("[elf-smirk] ActionGroup is not DefaultActionGroup: $groupType")
//                    continue
//                }
//                if (!group.containsAction(myAction)) {
//                    group.add(myAction)
//                    toolbar.updateActionsImmediately()
//                    logger.debug("[elf-smirk] Added action. containsAction=${group.containsAction(myAction)}")
//                } else {
//                    logger.debug("[elf-smirk] Action already present in group")
//                }
//            }
//        }
    }
}