package com.springbyexample.v2.buildtimeprocessing.aot;

import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.beans.factory.aot.BeanFactoryInitializationAotContribution;
import org.springframework.beans.factory.aot.BeanFactoryInitializationAotProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import com.springbyexample.v2.buildtimeprocessing.model.BuildTimeMessage;
import com.springbyexample.v2.buildtimeprocessing.service.BuildTimeProcessingService;

/**
 * Registers runtime hints during Spring AOT processing.
 *
 * @author Mujuzi Moses
 */
public class MessageAotProcessor implements BeanFactoryInitializationAotProcessor {

    private static final String SERVICE_BEAN_NAME = "buildTimeProcessingService";

    @Override
    public BeanFactoryInitializationAotContribution processAheadOfTime(ConfigurableListableBeanFactory beanFactory) {
        if (!beanFactory.containsBeanDefinition(SERVICE_BEAN_NAME)) {
            return null;
        }

        String beanClassName = beanFactory.getBeanDefinition(SERVICE_BEAN_NAME).getBeanClassName();

        if (!BuildTimeProcessingService.class.getName().equals(beanClassName)) {
            return null;
        }

        return (generationContext, beanFactoryInitializationCode) ->
                registerReflectionHints(generationContext);
    }

    private void registerReflectionHints(GenerationContext generationContext) {
        generationContext.getRuntimeHints().reflection().registerType(BuildTimeMessage.class,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
    }
}
