import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Buypolicy } from './buypolicy';

describe('Buypolicy', () => {
  let component: Buypolicy;
  let fixture: ComponentFixture<Buypolicy>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Buypolicy]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Buypolicy);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
