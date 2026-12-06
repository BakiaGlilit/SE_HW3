package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.components.TransformComponent;
import il.ac.tau.cs.software1.components.VelocityComponent;

/*
 * Sanity checks for Question 11 (addComponent and getComponent).
 * These are the examples from the assignment document, and not much more: passing them does
 * not guarantee a full grade. You are welcome to add tests of your own.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectTest {

    // A game object that does nothing, and two kinds of components that exist only in this test
    private static class Crate extends GameObject {
        @Override
        public void update() {
        }
    }

    private static class HealthComponent implements IComponent {
    }

    private static class ArmoredHealthComponent extends HealthComponent {
    }

    @Test
    void q11_everyObjectHasATransformAndAVelocity() {
        GameObject crate = new Crate();

        assertSame(crate.getTransformComponent(), crate.getComponent(TransformComponent.class));
        assertSame(crate.getVelocityComponent(), crate.getComponent(VelocityComponent.class));
    }

    @Test
    void q11_missingComponentIsNull() {
        GameObject crate = new Crate();
        HealthComponent health = new HealthComponent();
        crate.addComponent(health);

        assertSame(health, crate.getComponent(HealthComponent.class));
        // A HealthComponent is not an ArmoredHealthComponent, and no image was added
        assertNull(crate.getComponent(ArmoredHealthComponent.class));
        assertNull(crate.getComponent(ImageComponent.class));
    }

    @Test
    void q11_addedComponentIsFound() {
        GameObject crate = new Crate();
        HealthComponent health = new HealthComponent();
        ImageComponent image = new ImageComponent("crate");

        crate.addComponent(health);
        crate.addComponent(image);

        assertSame(health, crate.getComponent(HealthComponent.class));
        assertSame(image, crate.getComponent(ImageComponent.class));
        // No cast is needed: getComponent(ImageComponent.class) returns an ImageComponent
        assertEquals("crate", crate.getComponent(ImageComponent.class).imageName);
    }

    @Test
    void q11_firstInstanceOfTheTypeIsReturned() {
        GameObject crate = new Crate();
        ArmoredHealthComponent armored = new ArmoredHealthComponent();
        HealthComponent plain = new HealthComponent();

        crate.addComponent(armored);
        crate.addComponent(plain);

        // An ArmoredHealthComponent is also a HealthComponent, and it was added first
        assertSame(armored, crate.getComponent(HealthComponent.class));
        assertSame(armored, crate.getComponent(ArmoredHealthComponent.class));
        // Every component is an IComponent, and the transform is the first one that is added
        assertSame(crate.getTransformComponent(), crate.getComponent(IComponent.class));
    }

    @Test
    void q11_componentsAreNotSharedBetweenObjects() {
        GameObject first = new Crate();
        GameObject second = new Crate();

        HealthComponent health = new HealthComponent();
        first.addComponent(health);

        assertSame(health, first.getComponent(HealthComponent.class));
        assertNull(second.getComponent(HealthComponent.class));
    }
}
