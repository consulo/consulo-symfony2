package fr.adrienbrault.idea.symfony2plugin.doctrine.intention;

import com.jetbrains.php.lang.PhpFileType;
import com.jetbrains.php.lang.PhpLanguage;
import com.jetbrains.php.lang.psi.elements.PhpClass;
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.config.SymfonyPhpReferenceContributor;
import fr.adrienbrault.idea.symfony2plugin.doctrine.EntityHelper;
import fr.adrienbrault.idea.symfony2plugin.util.IdeHelper;
import fr.adrienbrault.idea.symfony2plugin.util.MethodMatcher;
import fr.adrienbrault.idea.symfony2plugin.util.PhpElementsUtil;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class DoctrineRepositoryClassConstantIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "symfony.DoctrineRepositoryClassConstantIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.doctrineRepositoryClassConstantDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PhpFileType.INSTANCE,
            SymfonyIntentionLocalize.doctrineRepositoryClassConstantBefore(),
            SymfonyIntentionLocalize.doctrineRepositoryClassConstantAfter()
        ));
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        Editor editor = context.editor();
        if (!(psiElement.getParent() instanceof StringLiteralExpression parent)) {
            return;
        }

        try {
            PhpClass phpClass = EntityHelper.resolveShortcutName(project, parent.getContents());
            if (phpClass == null) {
                throw new Exception("Can not resolve model class");
            }
            PhpElementsUtil.replaceElementWithClassConstant(phpClass, parent);
        }
        catch (Exception e) {
            IdeHelper.showErrorHintIfAvailable(editor, e.getMessage());
        }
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

        if (!(psiElement.getParent() instanceof StringLiteralExpression parent)) {
            return null;
        }

        if (StringUtils.isBlank(parent.getContents())) {
            return null;
        }

        return new MethodMatcher.StringParameterMatcher(parent, 0)
            .withSignature(SymfonyPhpReferenceContributor.REPOSITORY_SIGNATURES)
            .withSignature("Doctrine\\Persistence\\ObjectManager", "find")
            .withSignature("Doctrine\\Common\\Persistence\\ObjectManager", "find") // @TODO: missing somewhere
            .match() != null ? getName() : null;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.doctrineRepositoryClassConstantName();
    }
}
