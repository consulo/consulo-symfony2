package fr.adrienbrault.idea.symfony2plugin.intentions.php;

import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.psi.PhpPsiUtil;
import com.jetbrains.php.lang.psi.elements.Method;
import com.jetbrains.php.lang.psi.elements.PhpClass;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.action.generator.ServiceGenerateActionKt;
import org.jetbrains.yaml.YAMLFileType;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class PhpServiceIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "symfony.PhpServiceIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.phpServiceDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            YAMLFileType.YML,
            SymfonyIntentionLocalize.phpServiceBefore(),
            SymfonyIntentionLocalize.phpServiceAfter()
        ));
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        Editor editor = context.editor();
        Method parentByCondition = PhpPsiUtil.getParentByCondition(psiElement, true, Method.INSTANCEOF, null);
        if (parentByCondition == null) {
            return;
        }

        PhpClass phpClass = PhpPsiUtil.getParentByCondition(psiElement, true, PhpClass.INSTANCEOF, null);
        if (phpClass == null) {
            return;
        }

        ServiceGenerateActionKt.invokeServiceGenerator(project, phpClass.getContainingFile(), phpClass, editor);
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

        Method parentByCondition = PhpPsiUtil.getParentByCondition(psiElement, true, Method.INSTANCEOF, null);
        if (parentByCondition == null) {
            return null;
        }

        return PhpPsiUtil.<PhpClass>getParentByCondition(psiElement, true, PhpClass.INSTANCEOF, null) != null ? getName() : null;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.phpServiceName();
    }
}
