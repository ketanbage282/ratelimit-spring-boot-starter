
package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class KeyResolverTest {

    private final KeyResolver keyResolver = new KeyResolver();
    private final SampleService target = new SampleService();

    @Test
    void shouldResolveExpressionWithMultipleParameters() throws Exception {
        Method method = SampleService.class.getDeclaredMethod(
                "combine", String.class, String.class);

        String result = keyResolver.resolve(
                "#a + ':' + #b",
                method,
                new Object[]{"user", "123"},
                target
        );

        assertThat(result).isEqualTo("SampleService.combine:user:123");
    }

    @Test
    void shouldResolveNestedProperty() throws Exception {
        Method method = SampleService.class.getDeclaredMethod(
                "findUser", User.class);

        User user = new User(25L);

        String result = keyResolver.resolve(
                "#user.id",
                method,
                new Object[]{user},
                target
        );

        assertThat(result).isEqualTo("SampleService.findUser:25");
    }

    @Test
    void shouldResolveNullValue() throws Exception {
        Method method = SampleService.class.getDeclaredMethod(
                "findValue", String.class);

        String result = keyResolver.resolve(
                "#value",
                method,
                new Object[]{null},
                target
        );

        assertThat(result).isEqualTo("SampleService.findValue:null");
    }

    @Test
    void shouldFallbackToClassAndMethodWhenExpressionIsEmpty()
            throws Exception {
        Method method = SampleService.class.getDeclaredMethod(
                "withoutExpression");

        String result = keyResolver.resolve(
                "",
                method,
                new Object[]{},
                target
        );

        assertThat(result).isEqualTo("SampleService.withoutExpression");
    }

    static class SampleService {

        public void combine(String a, String b) {
        }

        public void findUser(User user) {
        }

        public void findValue(String value) {
        }

        public void withoutExpression() {
        }
    }

    static class User {

        private final Long id;

        User(Long id) {
            this.id = id;
        }

        public Long getId() {
            return id;
        }
    }
}
