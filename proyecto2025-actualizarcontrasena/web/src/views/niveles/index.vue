<template>
  <div class="q-pa-md">
    <!-- Barra de Búsqueda y Filtros -->
    <div class="q-mb-md">
      <div class="row q-gutter-md">
        <q-input
          v-model="state.blurry"
          filled
          dense
          placeholder="Buscar por nombre..."
          style="min-width: 300px"
          @keyup.enter="queryNivelesTableFun"
        >
          <template v-slot:append>
            <q-icon name="search" />
          </template>
        </q-input>

        <q-select
          v-model="state.statusFilter"
          filled
          dense
          emit-value
          map-options
          :options="statusOptions"
          label="Filtrar por Estado"
          style="min-width: 200px"
          @update:model-value="queryNivelesTableFun"
        />

        <q-btn 
          color="primary" 
          label="Buscar" 
          icon="search"
          @click="queryNivelesTableFun"
        />

        <q-btn 
          color="secondary" 
          label="Limpiar" 
          icon="clear"
          @click="clearFilters"
        />

        <q-space />

        <q-btn 
          color="primary" 
          label="Nuevo Nivel" 
          icon="add" 
          @click="openAddDialog"
        />
      </div>
    </div>

    <q-table
      class="my-sticky-header-column-table"
      flat bordered
      title="Gestión Niveles"
      color="primary"
      table-class="text-grey-8"
      table-header-class="text-brown"
      :rows="state.tableData"
      :columns="columns"
      row-key="codn"
      :visible-columns="visibleColumns"
      :pagination.sync="pagination"
    >
          <!-- Columna de Estado con Icono -->
          <template v-slot:body-cell-estado="props">
            <q-td :props="props">
              <q-icon 
                :name="props.row.estado === 1 ? 'check_circle' : 'cancel'" 
                :color="props.row.estado === 1 ? 'positive' : 'negative'"
                size="sm"
              >
                <q-tooltip>{{ props.row.estado === 1 ? 'Activo' : 'Baja' }}</q-tooltip>
              </q-icon>
            </q-td>
          </template>

          <!-- Columna de acciones -->
          <template v-slot:body-cell-acciones="props">
            <q-td :props="props">
              <q-btn 
                flat 
                dense 
                color="primary" 
                icon="edit" 
                @click="openEditDialog(props.row)"
                size="sm"
              >
                <q-tooltip>Modificar</q-tooltip>
              </q-btn>
              <q-btn 
                v-if="props.row.estado === 1"
                flat 
                dense 
                color="negative" 
                icon="delete" 
                @click="openDeleteDialog(props.row)"
                size="sm"
              >
                <q-tooltip>Eliminar</q-tooltip>
              </q-btn>
              <q-btn 
                v-if="props.row.estado === 0"
                flat 
                dense 
                color="positive" 
                icon="restore" 
                @click="openRestoreDialog(props.row)"
                size="sm"
              >
                <q-tooltip>Habilitar</q-tooltip>
              </q-btn>
            </q-td>
          </template>
        </q-table>

        <!-- Dialog para Adicionar -->
        <q-dialog v-model="dialogs.add" persistent>
          <q-card style="min-width: 400px">
            <q-card-section>
              <div class="text-h6">Adicionar Niveles</div>
            </q-card-section>

            <q-card-section>
              <q-input
                v-model="form.nombre"
                label="Nombre del Nivel"
                filled
                :rules="[val => !!val || 'El nombre es requerido']"
              />
            </q-card-section>

            <q-card-actions align="right">
              <q-btn flat label="Cancelar" color="negative" @click="closeAddDialog" />
              <q-btn flat label="Guardar" color="primary" @click="handleAdd" />
            </q-card-actions>
          </q-card>
        </q-dialog>

        <!-- Dialog para Modificar -->
        <q-dialog v-model="dialogs.edit" persistent>
          <q-card style="min-width: 400px">
            <q-card-section>
              <div class="text-h6">Modificar Datos de Nivel</div>
            </q-card-section>

            <q-card-section>
              <q-input
                v-model="form.nombre"
                label="Nombre del Nivel"
                filled
                :rules="[val => !!val || 'El nombre es requerido']"
              />
            </q-card-section>

            <q-card-actions align="right">
              <q-btn flat label="Cancelar" color="negative" @click="closeEditDialog" />
              <q-btn flat label="Modificar" color="primary" @click="handleEdit" />
            </q-card-actions>
          </q-card>
        </q-dialog>

        <!-- Dialog para Eliminar -->
        <q-dialog v-model="dialogs.delete" persistent>
          <q-card>
            <q-card-section>
              <div class="text-h6">¿Seguro de Eliminar Nivel?</div>
            </q-card-section>

            <q-card-section>
              ¿Está seguro de eliminar el nivel "{{ form.nombre }}"?
            </q-card-section>

            <q-card-actions align="right">
              <q-btn flat label="Cancelar" color="primary" @click="closeDeleteDialog" />
              <q-btn flat label="Aceptar" color="negative" @click="handleDelete" />
            </q-card-actions>
        </q-card>
      </q-dialog>

      <!-- Dialog para Habilitar -->
      <q-dialog v-model="dialogs.restore" persistent>
        <q-card>
          <q-card-section>
            <div class="text-h6">¿Seguro de Habilitar Nivel?</div>
          </q-card-section>

          <q-card-section>
            ¿Está seguro de habilitar el nivel "{{ form.nombre }}"?
          </q-card-section>

          <q-card-actions align="right">
            <q-btn flat label="Cancelar" color="negative" @click="closeRestoreDialog" />
            <q-btn flat label="Aceptar" color="primary" @click="handleRestore" />
          </q-card-actions>
      </q-card>
    </q-dialog>
   
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { queryNivelesTable, addNivel, editNivel, deleteNivel, toggleEstadoNivel } from '../../api/niveles/niveles'
import { errorMsg, successMsg } from '../../utils/message'
import { Notify } from 'quasar'

// ESTADO DE LA TABLA
const state = reactive({
    blurry: '',
    tableData: [],
    current: 1,
    size: 10,
    total: 0,
    statusFilter: null,
    typeFilter: '',
})

// ESTADO DE LOS DIALOGS
const dialogs = reactive({
    add: false,
    edit: false,
    delete: false,
    restore: false
})

// FORMULARIO
const form = reactive({
    codn: null,
    nombre: '',
    estado: 1
})

const columns = [
    { name: 'codn', label: 'Código', align: 'center', field: 'codn', sortable: true },
    { name: 'nombre', label: 'Nombre Nivel', align: 'left', field: 'nombre', sortable: true },
    { name: 'estado', label: 'Estado', align: 'center', field: 'estado', sortable: true },
    { name: 'acciones', label: 'Acciones', align: 'center', field: 'acciones' }
]

const visibleColumns = ref(['codn', 'nombre', 'estado', 'acciones'])

// Opciones de filtro de estado
const statusOptions = [
    { label: 'Todos', value: null },
    { label: 'Activos', value: 1 },
    { label: 'Bajas', value: 0 }
]

// Configuración de paginación
const pagination = ref({
    page: 1,
    rowsPerPage: 10,
    rowsNumber: 0
})

// Función para manejar cambios de paginación
const onRequest = (props) => {
    const { page, rowsPerPage } = props.pagination
    state.current = page
    state.size = rowsPerPage
    queryNivelesTableFun()
}

// Limpiar filtros
const clearFilters = () => {
    state.blurry = ''
    state.statusFilter = null
    state.current = 1
    queryNivelesTableFun()
}

// Funcion principal para consultar la tabla
const queryNivelesTableFun = () => {
    const params = {
        blurry: state.blurry,
        size: state.size,
        currentPage: state.current,
        status: state.statusFilter,
        type: state.typeFilter === '' ? null : state.typeFilter,
    }
    queryNivelesTable(params)
        .then((res) => {
            if (res.success) {
                state.tableData = res.data.records
                state.total = res.data.total
                pagination.value.page = state.current
                pagination.value.rowsPerPage = state.size
                pagination.value.rowsNumber = res.data.total
            } else {
                errorMsg(res.msg || 'Error al cargar los datos del nivel.')
            }
        })
        .catch(() => {
            errorMsg('Error al cargar los datos')
        })
}

// Abrir dialog de Adicionar
const openAddDialog = () => {
    form.codn = null
    form.nombre = ''
    form.estado = 1
    dialogs.add = true
}

// Cerrar dialog de Adicionar
const closeAddDialog = () => {
    dialogs.add = false
}

// Manejar Adicionar
const handleAdd = () => {
    if (!form.nombre.trim()) {
        errorMsg('El nombre es requerido')
        return
    }

    addNivel({ nombre: form.nombre, estado: 1 })
        .then((res) => {
            if (res.success) {
                successMsg('Nivel adicionado exitosamente')
                closeAddDialog()
                queryNivelesTableFun()
            } else {
                errorMsg(res.msg || 'Error al adicionar el nivel')
            }
        })
        .catch(() => {
            errorMsg('Error al adicionar el nivel')
        })
}

// Abrir dialog de Modificar
const openEditDialog = (row) => {
    form.codn = row.codn
    form.nombre = row.nombre
    form.estado = row.estado
    dialogs.edit = true
}

// Cerrar dialog de Modificar
const closeEditDialog = () => {
    dialogs.edit = false
}

// Manejar Modificar
const handleEdit = () => {
    if (!form.nombre.trim()) {
        errorMsg('El nombre es requerido')
        return
    }

    editNivel({ codn: form.codn, nombre: form.nombre, estado: form.estado })
        .then((res) => {
            if (res.success) {
                successMsg('Nivel modificado exitosamente')
                closeEditDialog()
                queryNivelesTableFun()
            } else {
                errorMsg(res.msg || 'Error al modificar el nivel')
            }
        })
        .catch(() => {
            errorMsg('Error al modificar el nivel')
        })
}

// Abrir dialog de Eliminar
const openDeleteDialog = (row) => {
    form.codn = row.codn
    form.nombre = row.nombre
    dialogs.delete = true
}

// Cerrar dialog de Eliminar
const closeDeleteDialog = () => {
    dialogs.delete = false
}

// Manejar Eliminar
const handleDelete = () => {
    deleteNivel(form.codn)
        .then((res) => {
            if (res.success) {
                successMsg('Nivel eliminado exitosamente')
                closeDeleteDialog()
                queryNivelesTableFun()
            } else {
                errorMsg(res.msg || 'Error al eliminar el nivel')
            }
        })
        .catch(() => {
            errorMsg('Error al eliminar el nivel')
        })
}

// Abrir dialog de Habilitar
const openRestoreDialog = (row) => {
    form.codn = row.codn
    form.nombre = row.nombre
    dialogs.restore = true
}

// Cerrar dialog de Habilitar
const closeRestoreDialog = () => {
    dialogs.restore = false
}

// Habilitar Nivel
const handleRestore = () => {
    toggleEstadoNivel({ codn: form.codn, estado: 1 })
        .then((res) => {
            if (res.success) {
                successMsg('Nivel habilitado exitosamente')
                closeRestoreDialog()
                queryNivelesTableFun()
            } else {
                errorMsg(res.msg || 'Error al habilitar el nivel')
            }
        })
        .catch(() => {
            errorMsg('Error al habilitar el nivel')
        })
}

onMounted(() => {
    queryNivelesTableFun()
})

</script>
<style lang="sass">
.my-sticky-header-column-table
  height: 80vh
  width: 100%
  max-width: 100%
  background: white

  tr th
    position: sticky
    z-index: 2
    background: #00b4ff

  thead tr:first-child th
    top: 0
    z-index: 3

  td:first-child, th:first-child
    position: sticky
    left: 0
    background-color: #e0f7ff
</style>
