package fr.adrienbrault.idea.symfony2plugin.navigation;

import com.jetbrains.twig.icons.TwigIcons;
import consulo.annotation.component.ExtensionImpl;
import consulo.content.scope.SearchScope;
import consulo.ide.navigation.GotoSymbolContributor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.IdFilter;
import consulo.navigation.NavigationItem;
import consulo.project.Project;
import consulo.project.content.scope.ProjectAwareSearchScope;
import fr.adrienbrault.idea.symfony2plugin.Symfony2ProjectComponent;
import fr.adrienbrault.idea.symfony2plugin.templating.util.TwigUtil;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
@ExtensionImpl
public class TwigMacroSymbolContributor implements GotoSymbolContributor {
    @Override
    public void processNames(Predicate<String> processor, SearchScope scope, @Nullable IdFilter filter) {
        Project project = scope instanceof ProjectAwareSearchScope projectAwareScope ? projectAwareScope.getProject() : null;
        if (project == null) {
            return;
        }
        if (!Symfony2ProjectComponent.isEnabled(project)) {
            return;
        }

        TwigUtil.getTwigMacroSet(project).forEach(processor::test);
    }

    @Override
    public void processElementsWithName(String name, Predicate<NavigationItem> processor, FindSymbolParameters parameters) {
        Project project = parameters.getProject();
        if (!Symfony2ProjectComponent.isEnabled(project)) {
            return;
        }

        for (PsiElement psiElement : TwigUtil.getTwigMacroTargets(project, name)) {
            processor.test(NavigationItemExStateless.create(psiElement, name, TwigIcons.TwigFileIcon, "Macro", true));
        }
    }
}
