package org.vicky.core.starterkits.logic.achievement;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.platform.ResourceId;

import java.util.ArrayList;
import java.util.List;

public record PlatformAdvancementDefinition(
        ResourceId id, @Nullable ResourceId parent, ResourceId icon,
        Component title, Component description, AdvancementFrame frame,
        boolean toast, boolean announce, boolean hidden, ResourceId background,
        List<String> criteria
) {

    private PlatformAdvancementDefinition(Builder builder) {
        this(builder.id, builder.parent, builder.icon, builder.title, builder.description, builder.frame, builder.toast, builder.announce, builder.hidden, builder.background, new ArrayList<>(builder.criteria));
    }

    public static Builder builder(ResourceId id) {
        return new Builder(id);
    }

    /**
     * {@code PlatformAdvancementDefinition} builder static inner class.
     */
    public static final class Builder {
        private final ResourceId id;
        private @Nullable ResourceId parent;
        private ResourceId background = ResourceId.parse("minecraft:textures/block/stone.png");
        private ResourceId icon;
        private Component title;
        private Component description;
        private AdvancementFrame frame;
        private final List<String> criteria = new ArrayList<>();
        private boolean toast = false;
        private boolean announce = false;
        private boolean hidden = false;


        /**
         * Sets the {@code id} and returns a reference to this Builder enabling method chaining.
         *
         * @param id the {@code id} to set
         */
        private Builder(ResourceId id) {
            this.id = id;
            setTitle(ComponentUtil.createTranslated("translations.advancement." + id.path()));
            setDescription(ComponentUtil.createTranslated("translations.advancement." + id.path() + ".description"));
        }

        /**
         * Sets the {@code parent} and returns a reference to this Builder enabling method chaining.
         *
         * @param parent the {@code parent} to set
         * @return a reference to this Builder
         */
        public Builder setParent(@Nullable ResourceId parent) {
            this.parent = parent;
            return this;
        }

        /**
         * Sets the {@code icon} and returns a reference to this Builder enabling method chaining.
         *
         * @param icon the {@code icon} to set
         * @return a reference to this Builder
         */
        public Builder setIcon(ResourceId icon) {
            this.icon = icon;
            return this;
        }

        public Builder setBackground(ResourceId background) {
            this.background = background;
            return this;
        }

        public Builder addCriteria(String criteria) {
            this.criteria.add(criteria);
            return this;
        }

        /**
         * Sets the {@code title} and returns a reference to this Builder enabling method chaining.
         *
         * @param title the {@code title} to set
         * @return a reference to this Builder
         */
        public Builder setTitle(Component title) {
            this.title = title;
            return this;
        }

        /**
         * Sets the {@code description} and returns a reference to this Builder enabling method chaining.
         *
         * @param description the {@code description} to set
         * @return a reference to this Builder
         */
        public Builder setDescription(Component description) {
            this.description = description;
            return this;
        }

        /**
         * Sets the {@code frame} and returns a reference to this Builder enabling method chaining.
         *
         * @param frame the {@code frame} to set
         * @return a reference to this Builder
         */
        public Builder setFrame(AdvancementFrame frame) {
            this.frame = frame;
            return this;
        }

        /**
         * Sets the {@code toast} to true (from default false) and returns a reference to this Builder enabling method chaining.
         *
         * @return a reference to this Builder
         */
        public Builder showToast() {
            this.toast = true;
            return this;
        }

        /**
         * Sets the {@code announce} to true (from default false) and returns a reference to this Builder enabling method chaining.
         *
         * @return a reference to this Builder
         */
        public Builder announce() {
            this.announce = true;
            return this;
        }

        /**
         * Sets the {@code hidden} and returns a reference to this Builder enabling method chaining.
         *
         * @param hidden the {@code hidden} to set
         * @return a reference to this Builder
         */
        public Builder setHidden(boolean hidden) {
            this.hidden = hidden;
            return this;
        }

        /**
         * Returns a {@code PlatformAdvancementDefinition} built from the parameters previously set.
         *
         * @return a {@code PlatformAdvancementDefinition} built with parameters of this {@code PlatformAdvancementDefinition.Builder}
         */
        public PlatformAdvancementDefinition build() {
            return new PlatformAdvancementDefinition(this);
        }
    }
}