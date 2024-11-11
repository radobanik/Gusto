package gusto.BL.facades.factories;

import gusto.AppContext;
import gusto.BL.facades.CategoryFacade;
import gusto.BL.facades.factories.interfaces.FacadeFactory;
import gusto.BL.facades.interfaces.ICategoryFacade;
import gusto.BL.facades.interfaces.IFacadeBase;
import gusto.DAL.repository.*;
import gusto.DAL.repository.interfaces.*;
import org.springframework.stereotype.Component;

@Component
public class FacadeFactoryImpl implements FacadeFactory {

    public FacadeFactoryImpl() {}
    public <T extends IFacadeBase<?, ?>> T createFacade(Class<T> facadeClass) {
        return AppContext.getContext().getBean(facadeClass);
    }
}
