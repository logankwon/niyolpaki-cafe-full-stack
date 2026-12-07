import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeEsMx from '@angular/common/locales/es-MX';
import { ApplicationConfig, LOCALE_ID, provideZoneChangeDetection } from '@angular/core';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideRouter } from '@angular/router';
import { provideIcons } from '@ng-icons/core';
import {
  tablerAlertTriangle,
  tablerChartBar,
  tablerCoffee,
  tablerCup,
  tablerHome,
  tablerLeaf,
  tablerLogout,
  tablerMenu2,
  tablerNotebook,
  tablerPackage,
  tablerPlus,
  tablerReceipt,
  tablerSearch,
  tablerUsers,
} from '@ng-icons/tabler-icons';
import { routes } from './app.routes';
import { authInterceptor } from './interceptors/auth.interceptor';

registerLocaleData(localeEsMx);

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideAnimationsAsync(),
    { provide: LOCALE_ID, useValue: 'es-MX' },
    provideIcons({
      tablerAlertTriangle,
  tablerChartBar,
  tablerCoffee,
  tablerCup,
  tablerHome,
      tablerLeaf,
      tablerLogout,
      tablerMenu2,
      tablerNotebook,
      tablerPackage,
      tablerPlus,
      tablerReceipt,
      tablerSearch,
      tablerUsers,
    }),
  ],
};
