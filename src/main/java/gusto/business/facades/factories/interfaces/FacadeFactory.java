package gusto.business.facades.factories.interfaces;

import gusto.business.facades.interfaces.IFacadeBase;

public interface FacadeFactory {
    <T extends IFacadeBase<?, ?>> T createFacade(Class<T> facadeClass);
}