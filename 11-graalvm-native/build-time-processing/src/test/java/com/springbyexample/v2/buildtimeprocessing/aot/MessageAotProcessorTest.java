package com.springbyexample.v2.buildtimeprocessing.aot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.beans.factory.aot.BeanFactoryInitializationAotContribution;
import org.springframework.beans.factory.aot.BeanFactoryInitializationCode;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;

import com.springbyexample.v2.buildtimeprocessing.model.BuildTimeMessage;
import com.springbyexample.v2.buildtimeprocessing.service.BuildTimeProcessingService;

/**
 * Tests for MessageAotProcessor.
 *
 * @author Mujuzi Moses
 */
public class MessageAotProcessorTest {

    private final MessageAotProcessor processor = new MessageAotProcessor();

    @Test
    void shouldReturnContributionWhenTargetBeanExists() {
        DefaultListableBeanFactory beanFactory = createBeanFactory(BuildTimeProcessingService.class);
        BeanFactoryInitializationAotContribution contribution = processor.processAheadOfTime(beanFactory);

        assertThat(contribution).isNotNull();
    }

    @Test
    void shouldReturnNullWhenTargetBeanDoesNotExist() {
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        BeanFactoryInitializationAotContribution contribution = processor.processAheadOfTime(beanFactory);

        assertThat(contribution).isNull();
    }

    @Test
    void shouldReturnNullWhenTargetBeanHasDifferentType() {
        DefaultListableBeanFactory beanFactory = createBeanFactory(String.class);
        BeanFactoryInitializationAotContribution contribution = processor.processAheadOfTime(beanFactory);

        assertThat(contribution).isNull();
    }

    @Test
    void shouldRegisterReflectionHintsWhenContributionIsApplied() {
        DefaultListableBeanFactory beanFactory = createBeanFactory(BuildTimeProcessingService.class);
        BeanFactoryInitializationAotContribution contribution = processor.processAheadOfTime(beanFactory);
        RuntimeHints runtimeHints = new RuntimeHints();
        GenerationContext generationContext = mock(GenerationContext.class);

        when(generationContext.getRuntimeHints()).thenReturn(runtimeHints);

        assertNotNull(contribution);
        contribution.applyTo(generationContext, mock(BeanFactoryInitializationCode.class));

        assertThat(RuntimeHintsPredicates.reflection().onType(BuildTimeMessage.class)).accepts(runtimeHints);

        Constructor<?> constructor;
        Method getContentMethod;

        try {
            constructor = BuildTimeMessage.class.getDeclaredConstructor(String.class);
            getContentMethod = BuildTimeMessage.class.getDeclaredMethod("content");
        } catch (NoSuchMethodException exception) {
            throw new AssertionError("Expected message members were not found.", exception);
        }

        assertThat(RuntimeHintsPredicates.reflection().onConstructorInvocation(constructor)).accepts(runtimeHints);
        assertThat(RuntimeHintsPredicates.reflection().onMethodInvocation(getContentMethod)).accepts(runtimeHints);
    }

    private DefaultListableBeanFactory createBeanFactory(Class<?> beanClass) {
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        RootBeanDefinition beanDefinition = new RootBeanDefinition();

        beanDefinition.setBeanClassName(beanClass.getName());
        beanFactory.registerBeanDefinition("buildTimeProcessingService", beanDefinition);

        return beanFactory;
    }
}
