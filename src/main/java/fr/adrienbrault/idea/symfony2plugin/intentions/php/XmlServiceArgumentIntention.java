package fr.adrienbrault.idea.symfony2plugin.intentions.php;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import consulo.xml.language.XMLLanguage;
import consulo.xml.language.XmlFileType;
import consulo.xml.language.psi.XmlTag;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.action.ServiceActionUtil;
import fr.adrienbrault.idea.symfony2plugin.stubs.ContainerCollectionResolver;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class XmlServiceArgumentIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "symfony.XmlServiceArgumentIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.xmlServiceArgumentDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            XmlFileType.INSTANCE,
            SymfonyIntentionLocalize.xmlServiceArgumentBefore(),
            SymfonyIntentionLocalize.xmlServiceArgumentAfter()
        ));
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        XmlTag xmlTag = ServiceActionUtil.getServiceTagValid(psiElement);
        if (xmlTag == null) {
            return;
        }

        List<String> args = ServiceActionUtil.getXmlMissingArgumentTypes(xmlTag, true, new ContainerCollectionResolver.LazyServiceCollector(project));
        if (args.isEmpty()) {
            return;
        }

        ServiceActionUtil.fixServiceArgument(args, xmlTag);
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        if (!psiElement.getLanguage().isKindOf(XMLLanguage.INSTANCE)) {
            return null;
        }

        if (psiElement.getContainingFile().getFileType() != XmlFileType.INSTANCE || !Symfony2ProjectComponent.isEnabled(project)) {
            return null;
        }

        XmlTag serviceTagValid = ServiceActionUtil.getServiceTagValid(psiElement);
        if (serviceTagValid == null) {
            return null;
        }

        if (!ServiceActionUtil.isValidXmlParameterInspectionService(serviceTagValid)) {
            return null;
        }

        return !ServiceActionUtil.getXmlMissingArgumentTypes(serviceTagValid, true, new ContainerCollectionResolver.LazyServiceCollector(project)).isEmpty()
            ? getName()
            : null;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.xmlServiceArgumentName();
    }

    @Override
    public boolean startInWriteAction() {
        return false;
    }
}
