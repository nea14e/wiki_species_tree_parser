import {Component, inject} from '@angular/core';
import {RootDataKeeperService} from '../common/root-data-keeper.service';
import {MatDialogRef} from '@angular/material/dialog';

@Component({
  selector: 'app-authors.component',
  imports: [],
  templateUrl: './authors.component.html',
  styleUrl: './authors.component.css',
})
export class AuthorsComponent {

  rootData = inject(RootDataKeeperService);
  private _dialogRef = inject(MatDialogRef<AuthorsComponent>);

  onCloseClick() {
    this._dialogRef.close();
  }
}
