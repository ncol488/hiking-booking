import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CreateHike } from './create-hike';

describe('CreateHike', () => {
  let component: CreateHike;
  let fixture: ComponentFixture<CreateHike>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateHike]
    })
      .compileComponents();

    fixture = TestBed.createComponent(CreateHike);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
