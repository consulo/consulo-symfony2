package fr.adrienbrault.idea.symfony2plugin.intentions.php;

import com.jetbrains.php.lang.PhpFileType;
import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.psi.elements.Method;
import com.jetbrains.php.lang.psi.elements.PhpModifier;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.component.util.Iconable;
import consulo.language.editor.WriteCommandAction;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import consulo.ui.ex.popup.JBPopupFactory;
import consulo.ui.image.Image;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.util.PhpElementsUtil;
import icons.SymfonyIcons;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Intention action to add parameters to route action methods (e.g., Request).
 *
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class RouteActionParameterIntention extends ElementIntentionTool implements Iconable {
    @Override
    public String getId() {
        return "symfony.RouteActionParameterIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.routeActionParameterDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PhpFileType.INSTANCE,
            SymfonyIntentionLocalize.routeActionParameterBefore(),
            SymfonyIntentionLocalize.routeActionParameterAfter()
        ));
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        Editor editor = context.editor();
        Method method = PsiTreeUtil.getParentOfType(psiElement, Method.class);
        if (method == null) {
            return;
        }

        List<String> availableFqns = RouteActionParameterIntentionKt.getAvailableRouteActionParameterFqns(method);
        if (availableFqns.isEmpty()) {
            return;
        }

        // Build display names: "ClassName (namespace)"
        List<String> displayNames = new ArrayList<>();
        Map<String, String> displayToFqn = new LinkedHashMap<>();
        for (String fqn : availableFqns) {
            String displayName = RouteActionParameterIntentionKt.formatRouteActionParameterDisplayName(fqn);
            displayNames.add(displayName);
            displayToFqn.put(displayName, fqn);
        }

        editor.showPopupInBestPositionFor(JBPopupFactory.getInstance().createPopupChooserBuilder(displayNames)
            .setTitle("Symfony: Add Parameter to Route Action")
            .setItemChosenCallback(selectedDisplay ->
                WriteCommandAction.writeCommandAction(project)
                    .withName("Add Route Action Parameter")
                    .<RuntimeException>run(() -> {
                        String fqn = displayToFqn.get(selectedDisplay);
                        String variableName = fqn != null ? RouteActionParameterIntentionKt.AVAILABLE_ROUTE_ACTION_PARAMETERS.get(fqn) : null;
                        if (variableName != null && fqn != null) {
                            PhpElementsUtil.addParameterToMethod(method, "\\" + fqn, variableName);
                        }
                    })
            )
            .createPopup());
    }

    @Override
    protected IntentionPreviewInfo generatePreview(IntentionContext previewContext) {
        return IntentionPreviewInfo.EMPTY;
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        if (!psiElement.getLanguage().isKindOf(PhpLanguage.INSTANCE)) {
            return null;
        }

        if (!Symfony2ProjectComponent.isEnabled(project)) {
            return null;
        }

        Method method = PsiTreeUtil.getParentOfType(psiElement, Method.class);
        if (method == null) {
            return null;
        }

        if (method.getAccess() != PhpModifier.Access.PUBLIC) {
            return null;
        }

        if (!RouteActionParameterIntentionKt.isMethodARouteAction(method)) {
            return null;
        }

        return !RouteActionParameterIntentionKt.getAvailableRouteActionParameterFqns(method).isEmpty() ? getName() : null;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.routeActionParameterName();
    }

    @Override
    public Image getIcon(int flags) {
        return SymfonyIcons.Symfony;
    }
}
