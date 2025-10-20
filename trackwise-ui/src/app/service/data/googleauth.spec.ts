import { TestBed } from '@angular/core/testing';

import { Googleauth } from './googleauth';

describe('Googleauth', () => {
  let service: Googleauth;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Googleauth);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
