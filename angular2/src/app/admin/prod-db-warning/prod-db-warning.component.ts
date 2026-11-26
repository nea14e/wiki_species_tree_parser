import {Component, input} from '@angular/core';

@Component({
  selector: 'app-prod-db-warning',
  imports: [],
  templateUrl: './prod-db-warning.component.html',
  styleUrl: './prod-db-warning.component.css',
})
export class ProdDbWarningComponent {
  isTestDb = input.required<boolean>();
}
