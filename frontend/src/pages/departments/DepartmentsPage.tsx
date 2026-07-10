import type { GridColDef } from '@mui/x-data-grid';
import { buildCrudApiFactory } from '../../api/crudFactory';
import CrudListPage from '../../components/common/CrudListPage';
import DepartmentForm from './DepartmentForm';
import { format } from 'date-fns';
import type { Department } from '../../types';

const departmentsCrudApi = buildCrudApiFactory<Department, unknown>('/departements');

const columns: GridColDef[] = [
  { field: 'id', headerName: 'ID', width: 80 },
  { field: 'nom', headerName: 'Nom', flex: 1, minWidth: 200 },
  {
    field: 'createdAt',
    headerName: 'Cr\u00e9\u00e9 le',
    width: 150,
    valueFormatter: (params) => params.value ? format(new Date(params.value), 'dd/MM/yyyy') : '',
  },
];

export default function DepartmentsPage() {
  return (
    <CrudListPage
      api={departmentsCrudApi}
      entityName="D\u00e9partement"
      title="D\u00e9partements"
      subtitle="Gestion des d\u00e9partements acad\u00e9miques"
      addLabel="Ajouter un d\u00e9partement"
      columns={columns}
      queryKey="departments"
      searchPlaceholder="Rechercher un d\u00e9partement..."
      renderForm={({ open, editingItem, onClose, onFormSuccess }) => (
        <DepartmentForm
          open={open}
          department={editingItem}
          onClose={onClose}
          onSuccess={onFormSuccess}
        />
      )}
    />
  );
}
