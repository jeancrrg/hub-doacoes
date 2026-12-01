import { go } from './shared/roteador.js';
import { iniciarMenu } from './shared/menu.js';
import './modules/cadastro/controller.js';
import './modules/necessidade/controller.js';

iniciarMenu();
go('explore');
