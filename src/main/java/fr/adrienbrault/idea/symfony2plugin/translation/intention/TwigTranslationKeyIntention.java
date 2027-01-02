package fr.adrienbrault.idea.symfony2plugin.translation.intention;

import com.jetbrains.twig.TwigFileType;
import com.jetbrains.twig.TwigLanguage;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.symfony2.intention.localize.SymfonyIntentionLocalize;
import consulo.util.lang.Pair;
import fr.adrienbrault.idea.symfony2plugin.stubs.indexes.TranslationStubIndex;
import fr.adrienbrault.idea.symfony2plugin.templating.TwigPattern;
import fr.adrienbrault.idea.symfony2plugin.templating.util.TwigUtil;
import fr.adrienbrault.idea.symfony2plugin.translation.TranslationKeyIntentionAndQuickFixAction;
import fr.adrienbrault.idea.symfony2plugin.translation.dict.TranslationUtil;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public final class TwigTranslationKeyIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "symfony.TwigTranslationKeyIntention";
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{SymfonyIntentionLocalize.groupSymfony()};
    }

    @Override
    public LocalizeValue getDescription() {
        return SymfonyIntentionLocalize.twigTranslationKeyDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            TwigFileType.INSTANCE,
            SymfonyIntentionLocalize.twigTranslationKeyBefore(),
            SymfonyIntentionLocalize.twigTranslationKeyAfter()
        ));
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement psiElement) {
        Project project = context.project();
        Editor editor = context.editor();
        Pair<String, String> pair = getKeyAndDomain(psiElement);
        if (pair == null) {
            return;
        }

        TranslationKeyIntentionAndQuickFixAction fix =
            new TranslationKeyIntentionAndQuickFixAction(pair.getFirst(), pair.getSecond(), new MyKeyDomainNotExistingCollector());
        fix.applyFix(project, IntentionContext.of(project, editor, psiElement.getContainingFile()).createDescriptor(fix));
    }

    @Override
    protected IntentionPreviewInfo generatePreview(IntentionContext previewContext) {
        return IntentionPreviewInfo.EMPTY;
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement psiElement) {
        if (!psiElement.getLanguage().isKindOf(TwigLanguage.INSTANCE)) {
            return null;
        }

        return getKeyAndDomain(psiElement) != null ? getName() : null;
    }

    @Override
    public LocalizeValue getName() {
        return SymfonyIntentionLocalize.twigTranslationKeyName();
    }

    private @Nullable Pair<String, String> getKeyAndDomain(PsiElement psiElement) {
        if (!TwigPattern.getTranslationKeyPattern("trans", "transchoice").accepts(psiElement)) {
            return null;
        }

        String key = psiElement.getText();
        if (StringUtils.isBlank(key)) {
            return null;
        }

        // get domain on file scope or method parameter
        String domainName = TwigUtil.getPsiElementTranslationDomain(psiElement);

        // inspection will take care of complete unknown key
        if (!TranslationUtil.hasTranslationKey(psiElement.getProject(), key, domainName)) {
            return null;
        }

        return Pair.create(key, domainName);
    }

    /**
     * Collect all domain files that are not providing the given key
     * Known VirtualFiles are filtered out based on the index
     */
    private static final class MyKeyDomainNotExistingCollector implements TranslationKeyIntentionAndQuickFixAction.DomainCollector {
        @Override
        public Collection<PsiFile> collect(Project project, String key, String domain) {
            return TranslationUtil.getDomainPsiFiles(project, domain).stream()
                .filter(psiFile -> !isDomainAndKeyInPsi(psiFile, key, domain))
                .collect(Collectors.toList());
        }

        private boolean isDomainAndKeyInPsi(PsiFile psiFile, String key, String domain) {
            List<Set<String>> values = FileBasedIndex.getInstance()
                .getValues(TranslationStubIndex.KEY, domain, GlobalSearchScope.fileScope(psiFile));

            for (Set<String> value : values) {
                if (value.contains(key)) {
                    return true;
                }
            }

            return false;
        }
    }
}
