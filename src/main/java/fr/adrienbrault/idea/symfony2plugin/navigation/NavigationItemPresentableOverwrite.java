package fr.adrienbrault.idea.symfony2plugin.navigation;

import consulo.annotation.access.RequiredReadAction;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.navigation.NavigationResult;
import consulo.navigation.NavigationRequest;
import consulo.navigation.NavigateOptions;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNavigationSupport;
import consulo.localize.LocalizeValue;
import consulo.navigation.ItemPresentation;
import consulo.navigation.Navigatable;
import consulo.navigation.NavigationItem;
import consulo.ui.image.Image;
import org.jspecify.annotations.Nullable;

/**
 * @author Daniel Espendiller <daniel@espendiller.net>
 */
public class NavigationItemPresentableOverwrite implements NavigationItem, ItemPresentation {

    private final PsiElement psiElement;

    private final String presentableText;

    private final Image icon;

    private final String locationString;
    private final String name;

    private NavigationItemPresentableOverwrite(PsiElement psiElement, String presentableText, Image icon, String locationString, String name) {
        this.psiElement = psiElement;
        this.presentableText = presentableText;
        this.name = name;
        this.icon = icon;
        this.locationString = locationString;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Nullable
    @Override
    public ItemPresentation getPresentation() {
        return new ItemPresentation() {
            @Override
            public LocalizeValue getPresentableText() {
                return LocalizeValue.of(NavigationItemPresentableOverwrite.this.presentableText);
            }

            @Override
            public String getLocationString() {
                return NavigationItemPresentableOverwrite.this.locationString;
            }

            @Override
            public @Nullable Image getIcon() {
                return NavigationItemPresentableOverwrite.this.getIcon();
            }
        };
    }

    @Override
    public Coroutine<NavigationRequest, NavigationResult> navigateAsync() {
        return PsiNavigationSupport.getInstance().navigateAsync(this.psiElement);
    }

    @Override
    @RequiredReadAction
    public NavigateOptions calcNavigateOptions() {
        return NavigateOptions.of(PsiNavigationSupport.getInstance().canNavigate(this.psiElement));
    }

    @Override
    public String toString() {
        return this.presentableText;
    }

    @Override
    public LocalizeValue getPresentableText() {
        return LocalizeValue.of(presentableText);
    }

    @Override
    public String getLocationString() {
        return this.locationString;
    }
    
    @Nullable
    @Override
    public Image getIcon() {
        return icon;
    }

    public static NavigationItemPresentableOverwrite create(PsiElement psiElement, String presentableText, Image icon, String locationString, boolean appendBundleLocation, String name) {
        String locationPathString = locationString;

        if (appendBundleLocation) {
            PsiFile psiFile = psiElement.getContainingFile();
            if (psiFile != null) {
                locationPathString = NavigationItemEx.buildBundleLocationString(locationString, psiFile);
            }
        }

        return new NavigationItemPresentableOverwrite(
            psiElement,
            presentableText,
            icon,
            locationPathString,
            name
        );
    }
}

