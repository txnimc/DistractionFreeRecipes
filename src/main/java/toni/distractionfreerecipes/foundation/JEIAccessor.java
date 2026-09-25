package toni.distractionfreerecipes.foundation;

import mezz.jei.common.util.ImmutableRect2i;

public interface JEIAccessor {


    public boolean distractionFreeRecipes$isSearchEmpty();

    #if AFTER_21_1
    public boolean distractionFreeRecipes$isHidden();
    #endif
}
