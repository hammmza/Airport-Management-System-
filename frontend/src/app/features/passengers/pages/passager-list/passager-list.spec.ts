import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { API_BASE_URL } from '../../../../core/config/api.config';
import { PassagerList } from './passager-list';

/** Loading, error and empty states of a list page (same pattern on every list). */
describe('PassagerList', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [PassagerList],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('shows a skeleton while loading, then the empty state', async () => {
    const fixture = TestBed.createComponent(PassagerList);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('app-skeleton [role="status"]')?.textContent).toContain('Chargement');

    http.expectOne(`${API_BASE_URL}/passagers`).flush([]);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.querySelector('app-skeleton')).toBeNull();
    expect(page.textContent).toContain('Aucun passager trouvé');
  });

  it('shows an error with a retry button that sends the request again', async () => {
    const fixture = TestBed.createComponent(PassagerList);
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;

    http.expectOne(`${API_BASE_URL}/passagers`).error(new ProgressEvent('error'), { status: 0 });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')?.textContent).toContain(
      'Impossible de charger les données',
    );
    // An error must not look like an empty list.
    expect(page.textContent).not.toContain('Aucun passager trouvé');

    const retry = Array.from(page.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Réessayer'),
    );
    retry!.click();
    fixture.detectChanges();
    http.expectOne(`${API_BASE_URL}/passagers`).flush([]);
  });
});
