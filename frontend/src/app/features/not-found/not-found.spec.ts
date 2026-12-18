import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { routes } from '../../app.routes';

/** The real route table: an unknown URL must show the "not found" page, not the dashboard. */
describe('NotFound route', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('shows "Page introuvable" for an unknown URL', async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/cette-page-n-existe-pas');
    const page = harness.routeNativeElement as HTMLElement;
    expect(page.textContent).toContain('Page introuvable');
    expect(page.querySelector('a[href="/"]')?.textContent).toContain('Tableau de bord');
  });

  it('also catches unknown URLs under /passengers', async () => {
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/passengers/inconnu/chemin/long');
    expect((harness.routeNativeElement as HTMLElement).textContent).toContain('Page introuvable');
  });
});
