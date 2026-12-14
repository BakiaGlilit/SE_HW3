package il.ac.tau.cs.software1.core;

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
 * Edge cases for Question 11 (addComponent and getComponent).
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectEdgeCasesTest {

    private static class Crate extends GameObject {
        @Override
        public void update() {
        }
    }

    // An interface that extends IComponent, and classes that implement it in different ways
    private interface Damageable extends IComponent {
    }

    private static class HealthComponent implements Damageable {
    }

    private static class ArmoredHealthComponent extends HealthComponent {
    }

    private static class ShieldComponent implements Damageable {
    }

    private static class SoundComponent implements IComponent {
    }

    @Test
    void q11_severalComponentsOfTheSameTypeReturnTheFirst() {
        GameObject crate = new Crate();
        ImageComponent first = new ImageComponent("first");
        ImageComponent second = new ImageComponent("second");
        ImageComponent third = new ImageComponent("third");

        crate.addComponent(first);
        crate.addComponent(second);
        crate.addComponent(third);

        assertSame(first, crate.getComponent(ImageComponent.class));
    }

    @Test
    void q11_aLaterSubclassDoesNotHideAnEarlierSuperclassInstance() {
        GameObject crate = new Crate();
        HealthComponent plain = new HealthComponent();
        ArmoredHealthComponent armored = new ArmoredHealthComponent();

        crate.addComponent(plain);
        crate.addComponent(armored);

        // plain was added first and is a HealthComponent
        assertSame(plain, crate.getComponent(HealthComponent.class));
        // only armored is an ArmoredHealthComponent, even though it was added later
        assertSame(armored, crate.getComponent(ArmoredHealthComponent.class));
    }

    @Test
    void q11_lookupByAnInterfaceType() {
        GameObject crate = new Crate();
        SoundComponent sound = new SoundComponent();
        ShieldComponent shield = new ShieldComponent();
        HealthComponent health = new HealthComponent();

        crate.addComponent(sound);
        crate.addComponent(shield);
        crate.addComponent(health);

        // shield is the first component that implements Damageable
        assertSame(shield, crate.getComponent(Damageable.class));
        assertSame(health, crate.getComponent(HealthComponent.class));
        assertSame(sound, crate.getComponent(SoundComponent.class));
    }

    @Test
    void q11_interfaceTypeWithNoImplementationIsNull() {
        GameObject crate = new Crate();
        crate.addComponent(new SoundComponent());

        assertNull(crate.getComponent(Damageable.class));
    }

    @Test
    void q11_builtInComponentsComeBeforeAddedOnes() {
        GameObject crate = new Crate();
        TransformComponent anotherTransform = new TransformComponent();
        VelocityComponent anotherVelocity = new VelocityComponent();

        crate.addComponent(anotherTransform);
        crate.addComponent(anotherVelocity);

        // The constructor already added a transform and a velocity, and they come first
        assertSame(crate.getTransformComponent(), crate.getComponent(TransformComponent.class));
        assertSame(crate.getVelocityComponent(), crate.getComponent(VelocityComponent.class));
        assertSame(crate.getTransformComponent(), crate.getComponent(IComponent.class));
    }

    @Test
    void q11_lookupDoesNotRemoveTheComponent() {
        GameObject crate = new Crate();
        HealthComponent health = new HealthComponent();
        crate.addComponent(health);

        assertSame(health, crate.getComponent(HealthComponent.class));
        assertSame(health, crate.getComponent(HealthComponent.class));
        assertSame(health, crate.getComponent(Damageable.class));
        assertSame(health, crate.getComponent(HealthComponent.class));
    }

    @Test
    void q11_theSameComponentAddedTwice() {
        GameObject crate = new Crate();
        HealthComponent health = new HealthComponent();
        ShieldComponent shield = new ShieldComponent();

        crate.addComponent(health);
        crate.addComponent(health);
        crate.addComponent(shield);

        assertSame(health, crate.getComponent(Damageable.class));
        assertSame(shield, crate.getComponent(ShieldComponent.class));
    }

    @Test
    void q11_oneComponentInstanceOnTwoObjects() {
        GameObject first = new Crate();
        GameObject second = new Crate();
        HealthComponent shared = new HealthComponent();

        first.addComponent(shared);
        second.addComponent(shared);
        second.addComponent(new SoundComponent());

        assertSame(shared, first.getComponent(HealthComponent.class));
        assertSame(shared, second.getComponent(HealthComponent.class));
        // Adding the sound to second must not add it to first
        assertNull(first.getComponent(SoundComponent.class));
    }

    @Test
    void q11_objectsCreatedLaterStartWithoutAddedComponents() {
        GameObject first = new Crate();
        first.addComponent(new HealthComponent());
        first.addComponent(new ImageComponent("crate"));

        GameObject later = new Crate();

        assertNull(later.getComponent(HealthComponent.class));
        assertNull(later.getComponent(ImageComponent.class));
        assertSame(later.getTransformComponent(), later.getComponent(TransformComponent.class));
    }

    @Test
    void q11_manyComponents() {
        GameObject crate = new Crate();
        for (int i = 0; i < 1000; i++) {
            crate.addComponent(new SoundComponent());
        }
        HealthComponent health = new HealthComponent();
        crate.addComponent(health);

        assertSame(health, crate.getComponent(HealthComponent.class));
        assertNull(crate.getComponent(ShieldComponent.class));
    }
}
