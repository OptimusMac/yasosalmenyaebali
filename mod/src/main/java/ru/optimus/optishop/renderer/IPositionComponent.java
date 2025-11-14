package ru.optimus.optishop.renderer;

import lombok.AllArgsConstructor;

@FunctionalInterface
public interface IPositionComponent {


    ComponentPos getPosition(RendererComponent rendererComponent);


    @AllArgsConstructor
    class ComponentPos {
        public int x;
        public int y;
        public int width;
        public int height;


        public static ComponentPos of(int x, int y, int width, int height) {
            return new ComponentPos(x, y, width, height);
        }

        public void update(RendererComponent rendererComponent) {
            rendererComponent.getSettingsComponent().update(x, y, width, height);
        }
    }
}
