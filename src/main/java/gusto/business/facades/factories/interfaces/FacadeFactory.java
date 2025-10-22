package gusto.business.facades.factories.interfaces;

import gusto.business.facades.interfaces.FacadeBase;

public interface FacadeFactory {
    <T extends FacadeBase<?, ?>> T createFacade(Class<T> facadeClass);
}