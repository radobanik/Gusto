package gusto.BL.facades.factories.interfaces;

import gusto.BL.facades.interfaces.IFacadeBase;

public interface FacadeFactory {
    <T extends IFacadeBase<?, ?>> T createFacade(Class<T> facadeClass);
}