package gusto.business.facades.factories;

import gusto.AppContext;
import gusto.business.facades.factories.interfaces.FacadeFactory;
import gusto.business.facades.interfaces.FacadeBase;
import org.springframework.stereotype.Component;

@Component
public class FacadeFactoryImpl implements FacadeFactory {

    public FacadeFactoryImpl() {
    }

    public <T extends FacadeBase<?, ?>> T createFacade(Class<T> facadeClass) {
        return AppContext.getClass(facadeClass);
    }
}
