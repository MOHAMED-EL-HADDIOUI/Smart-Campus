import { useQuery } from '@tanstack/react-query';
import type { GridColDef } from '@mui/x-data-grid';
import { modulesApi, accreditationsApi } from '../../api/endpoints';
import { buildCrudApiFactory } from '../../api/crudFactory';
import CrudListPage from '../../components/common/CrudListPage';
import ModuleForm from './ModuleForm';
import type { Module } from '../../types';
import { format } from 'date-fns';

const modulesCrudApi = buildCrudApiFactory<Module, { titre: string; description: string; accreditationId: number }>('/modules');

const columns: GridColDef[] = [
  { field: 'id', headerName: 'ID', width: 80 },
  { field: 'titre', headerName: 'Titre', flex: 1, minWidth: 200 },
  { field: 'description', headerName: 'Description', flex: 1, minWidth: 200 },
  { field: 'accreditationId', headerName: 'Accreditation ID', width: 160 },
  {
    field: 'createdAt',
    headerName: 'Cr\u00e9\u00e9 le',
    width: 150,
    valueFormatter: (value: string) => value ? format(new Date(value), 'dd/MM/yyyy') : '',
  },
];

export default function ModulesPage() {
  const { data: accreditations } = useQuery({
    queryKey: ['accreditations-list'],
    queryFn: () => accreditationsApi.getAll({ size: 100 }),
  });

  return (
    <CrudListPage
      api={modulesCrudApi}
      entityName="Module"
      title="Modules"
      subtitle="Manage course modules"
      addLabel="Add Module"
      columns={columns}
      queryKey="modules"
      searchPlaceholder="Search modules..."
      renderForm={({ open, editingItem, onClose, onFormSuccess }) => (
        <ModuleForm
          open={open}
          module={editingItem}
          accreditations={accreditations?.content || []}
          onClose={() => { onClose(); onFormSuccess(); }}
        />
      )}
    />
  );
}
