import "vuetify/styles";
import { createVuetify } from "vuetify";

const vuetify = createVuetify({
  defaults: {
    VCard: {
      elevation: 0,
      rounded: "lg"
    },
    VBtn: {
      rounded: "lg",
      style: "letter-spacing: 0.01em; font-weight: 700; text-transform: none;"
    },
    VTextField: {
      density: "comfortable"
    },
    VSelect: {
      density: "comfortable"
    }
  },
  theme: {
    defaultTheme: "campusLight",
    themes: {
      campusLight: {
        dark: false,
        colors: {
          primary: "#0F62FE",
          secondary: "#009F86",
          accent: "#FF7A59",
          background: "#F3F6FB",
          surface: "#FFFFFF",
          info: "#2680EB",
          success: "#2D9D78",
          warning: "#F08C00",
          error: "#DA1E28"
        }
      }
    }
  }
});

export default vuetify;
