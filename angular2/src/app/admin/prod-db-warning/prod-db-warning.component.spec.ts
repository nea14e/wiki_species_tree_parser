import {ComponentFixture, TestBed} from '@angular/core/testing';

import {ProdDbWarningComponent} from './prod-db-warning.component';

describe('ProdDbWarningComponent', () => {
  let component: ProdDbWarningComponent;
  let fixture: ComponentFixture<ProdDbWarningComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProdDbWarningComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ProdDbWarningComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
