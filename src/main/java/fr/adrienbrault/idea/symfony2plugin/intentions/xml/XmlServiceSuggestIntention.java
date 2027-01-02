package fr.adrienbrault.idea.symfony2plugin.intentions.xml;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import consulo.util.collection.ContainerUtil;
import consulo.xml.language.XMLLanguage;
import consulo.xml.language.XmlFileType;
import consulo.xml.language.psi.XmlTag;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.action.ServiceActionUtil;
import fr.adrienbrault.idea.symfony2plugin.config.xml.XmlHelper;
import fr.adrienbrault.idea.symfony2plugin.intentions.ui.ServiceSuggestDialog;
import fr.adrienbrault.idea.symfony2plugin.util.IdeHelper;
import fr.adrienbrault.idea.symfony2plugin.util.dict.ServiceUtil;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class XmlServiceSuggestIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "symfony.XmlServiceSuggestIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.xmlServiceSuggestDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            XmlFileType.INSTANCE,
            SymfonyIntentionLocalize.xmlServiceSuggestBefore(),
            SymfonyIntentionLocalize.xmlServiceSuggestAfter()
        ));
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        if (!psiElement.getLanguage().isKindOf(XMLLanguage.INSTANCE)) {
            return null;
        }

        if (!Symfony2ProjectComponent.isEnabled(project)) {
            return null;
        }

        XmlTag argumentTag = PsiTreeUtil.getParentOfType(psiElement, XmlTag.class);
        if (argumentTag == null || !"argument".equals(argumentTag.getName())) {
            return null;
        }

        return ServiceActionUtil.getServiceTagValid(psiElement) != null ? getName() : null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        Editor editor = context.editor();
        XmlTag xmlTag = ServiceActionUtil.getServiceTagValid(psiElement);
        if (xmlTag == null) {
            return;
        }

        String aClass = XmlHelper.getClassFromServiceDefinition(xmlTag);
        if (aClass == null || StringUtils.isBlank(aClass)) {
            return;
        }

        XmlTag argumentTag = PsiTreeUtil.getParentOfType(psiElement, XmlTag.class);
        if (argumentTag == null) {
            return;
        }

        int argumentIndex = XmlHelper.getArgumentIndex(argumentTag);

        Set<String> suggestions = ServiceUtil.getServiceSuggestionsForServiceConstructorIndex(project, aClass, argumentIndex);
        if (suggestions.isEmpty()) {
            IdeHelper.showErrorHintIfAvailable(editor, "No suggestion found");
            return;
        }

        ServiceSuggestDialog.create(editor, suggestions, new MyInsertCallback(argumentTag));
    }

    @Override
    protected IntentionPreviewInfo generatePreview(IntentionContext previewContext) {
        return IntentionPreviewInfo.EMPTY;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.xmlServiceSuggestName();
    }

    public static class MyInsertCallback implements ServiceSuggestDialog.Callback {
        private final XmlTag myArgumentTag;

        public MyInsertCallback(XmlTag argumentTag) {
            myArgumentTag = argumentTag;
        }

        @Override
        public void insert(String selected) {
            // set type="service" for lazy devs
            if (ContainerUtil.find(myArgumentTag.getAttributes(), xmlAttribute -> "type".equals(xmlAttribute.getName())) == null) {
                myArgumentTag.setAttribute("type", "service");
            }

            // append type="SERVICE"
            myArgumentTag.setAttribute("id", selected);
        }
    }
}
