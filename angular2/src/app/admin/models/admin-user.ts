export class AdminUser {
  id!: number;
  description!: string;
  password!: string;
  rights_list: string[] = [];
  is_blocked = false;
}
