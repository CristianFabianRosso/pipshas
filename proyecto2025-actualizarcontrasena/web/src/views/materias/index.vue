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
          @keyup.enter="queryMateriasTableFun"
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
          @update:model-value="queryMateriasTableFun"
        />

        <q-btn 
          color="primary" 
          label="Buscar" 
          icon="search"
          @click="queryMateriasTableFun"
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
          label="Nuevo Materia" 
          icon="add" 
          @click="openAddDialog"
        />
      </div>
    </div>

    <q-table
      class="my-sticky-header-column-table"
      flat bordered
      title="Gestión Materias"
      color="primary"
      table-class="text-grey-8"
      table-header-class="text-brown"
      :rows="state.tableData"
      :columns="columns"
      row-key="codmat"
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
                color="info" 
                icon="list" 
                @click="openParalelosDialog(props.row)"
                size="sm"
              >
                <q-tooltip>Paralelos</q-tooltip>
              </q-btn>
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
          <q-card style="min-width: 450px">
            <q-card-section>
              <div class="text-h6">Adicionar Materias</div>
            </q-card-section>

            <q-card-section>
              <q-input
                v-model="form.codmat"
                label="Sigla"
                filled
                :rules="[val => !!val || 'La sigla es requerida']"
                class="q-mb-md"
              />
              <q-input
                v-model="form.nombre"
                label="Nombre Materia"
                filled
                :rules="[val => !!val || 'El nombre es requerido']"
                class="q-mb-md"
              />
              <q-select
                v-model="form.codn"
                :options="nivelesList"
                option-value="codn"
                option-label="nombre"
                emit-value
                map-options
                label="Nivel"
                filled
                :rules="[val => val !== null || 'El nivel es requerido']"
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
          <q-card style="min-width: 450px">
            <q-card-section>
              <div class="text-h6">Modificar Datos de Materias</div>
            </q-card-section>

            <q-card-section>
              <q-input
                v-model="form.codmat"
                label="Sigla"
                filled
                readonly
                class="q-mb-md"
              />
              <q-input
                v-model="form.nombre"
                label="Nombre Materia"
                filled
                :rules="[val => !!val || 'El nombre es requerido']"
                class="q-mb-md"
              />
              <q-select
                v-model="form.codn"
                :options="nivelesList"
                option-value="codn"
                option-label="nombre"
                emit-value
                map-options
                label="Nivel"
                filled
                :rules="[val => val !== null || 'El nivel es requerido']"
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
              <div class="text-h6">¿Seguro de Eliminar?</div>
            </q-card-section>

            <q-card-section>
              ¿Está seguro de eliminar la materia "{{ form.nombre }}"?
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
            <div class="text-h6">¿Seguro de Habilitar Materias?</div>
          </q-card-section>

          <q-card-section>
            ¿Está seguro de habilitar la materia "{{ form.nombre }}"?
          </q-card-section>

          <q-card-actions align="right">
            <q-btn flat label="Cancelar" color="negative" @click="closeRestoreDialog" />
            <q-btn flat label="Aceptar" color="primary" @click="handleRestore" />
          </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Dialog para Gestión de Paralelos -->
    <q-dialog v-model="dialogs.paralelos" persistent full-width>
      <q-card style="min-width: 800px">
        <q-card-section>
          <div class="text-h6">Gestión Paralelos - {{ selectedMateria.nombre }}</div>
        </q-card-section>

        <q-card-section>
          <div class="row q-gutter-md q-mb-md">
            <q-btn 
              color="primary" 
              label="Nuevo Paralelo" 
              icon="add" 
              @click="openAddParaleloDialog"
            />
          </div>

          <q-table
            flat bordered
            title="Paralelos asignados"
            :rows="paralelosData"
            :columns="paralelosColumns"
            row-key="codpar"
            :pagination="paralelosPagination"
          >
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

            <template v-slot:body-cell-acciones="props">
              <q-td :props="props">
                <q-btn 
                  flat 
                  dense 
                  color="negative" 
                  icon="delete" 
                  @click="deleteParalelo(props.row)"
                  size="sm"
                >
                  <q-tooltip>Eliminar</q-tooltip>
                </q-btn>
              </q-td>
            </template>
          </q-table>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cerrar" color="primary" @click="closeParalelosDialog" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Dialog para Adicionar Paralelo -->
    <q-dialog v-model="dialogs.addParalelo" persistent>
      <q-card style="min-width: 400px">
        <q-card-section>
          <div class="text-h6">Adicionar Paralelo</div>
        </q-card-section>

        <q-card-section>
          <q-select
            v-model="paraleloForm.codpar"
            :options="paralelosList"
            option-value="codp"
            option-label="nombre"
            emit-value
            map-options
            label="Nombre Paralelo"
            filled
            :rules="[val => val !== null || 'El paralelo es requerido']"
            class="q-mb-md"
          />
          <q-input
            v-model.number="paraleloForm.gestion"
            label="Gestión"
            filled
            type="number"
            :rules="[val => !!val || 'La gestión es requerida']"
          />
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancelar" color="negative" @click="closeAddParaleloDialog" />
          <q-btn flat label="Guardar" color="primary" @click="handleAddParalelo" />
        </q-card-actions>
      </q-card>
    </q-dialog>
   
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { 
  queryMateriasTable, 
  addMateria, 
  editMateria, 
  deleteMateria, 
  toggleEstadoMateria,
  getParalelosByMateria,
  addParaleloToMateria,
  deleteParaleloFromMateria,
  getNivelesList,
  getParalelosList
} from '../../api/materias/materias'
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
    restore: false,
    paralelos: false,
    addParalelo: false
})

// FORMULARIO
const form = reactive({
    codmat: '',
    nombre: '',
    codn: null,
    estado: 1
})

// Materia seleccionada para gestión de paralelos
const selectedMateria = reactive({
    codmat: '',
    nombre: ''
})

// Datos de paralelos
const paralelosData = ref([])

// Formulario para agregar paralelo
const paraleloForm = reactive({
    codpar: null,
    gestion: new Date().getFullYear()
})

// Listas para selects
const nivelesList = ref([])
const paralelosList = ref([])

const columns = [
    { name: 'codmat', label: 'Sigla', align: 'center', field: 'codmat', sortable: true },
    { name: 'nombre', label: 'Nombre Materia', align: 'left', field: 'nombre', sortable: true },
    { name: 'nombreNivel', label: 'Nivel', align: 'center', field: 'nombreNivel', sortable: true },
    { name: 'estado', label: 'Estado', align: 'center', field: 'estado', sortable: true },
    { name: 'acciones', label: 'Acciones', align: 'center', field: 'acciones' }
]

const paralelosColumns = [
    { name: 'nombreParalelo', label: 'Paralelo', align: 'center', field: 'nombreParalelo', sortable: true },
    { name: 'gestion', label: 'Gestión', align: 'center', field: 'gestion', sortable: true },
    { name: 'estado', label: 'Estado', align: 'center', field: 'estado', sortable: true },
    { name: 'acciones', label: 'Acciones', align: 'center', field: 'acciones' }
]

const visibleColumns = ref(['codmat', 'nombre', 'nombreNivel', 'estado', 'acciones'])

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

const paralelosPagination = ref({
    page: 1,
    rowsPerPage: 10
})

// Limpiar filtros
const clearFilters = () => {
    state.blurry = ''
    state.statusFilter = null
    state.current = 1
    queryMateriasTableFun()
}

// Cargar listas para selects
const loadNivelesList = () => {
    getNivelesList()
        .then((res) => {
            if (res.success) {
                nivelesList.value = res.data.records || []
            }
        })
        .catch(() => {
            errorMsg('Error al cargar lista de niveles')
        })
}

const loadParalelosList = () => {
    getParalelosList()
        .then((res) => {
            if (res.success) {
                paralelosList.value = res.data.records || []
            }
        })
        .catch(() => {
            errorMsg('Error al cargar lista de paralelos')
        })
}

// Funcion principal para consultar la tabla
const queryMateriasTableFun = () => {
    const params = {
        blurry: state.blurry,
        size: state.size,
        currentPage: state.current,
        status: state.statusFilter,
        type: state.typeFilter === '' ? null : state.typeFilter,
    }
    queryMateriasTable(params)
        .then((res) => {
            if (res.success) {
                state.tableData = res.data.records
                state.total = res.data.total
                pagination.value.page = state.current
                pagination.value.rowsPerPage = state.size
                pagination.value.rowsNumber = res.data.total
            } else {
                errorMsg(res.msg || 'Error al cargar los datos de materias.')
            }
        })
        .catch(() => {
            errorMsg('Error al cargar los datos')
        })
}

// Abrir dialog de Adicionar
const openAddDialog = () => {
    form.codmat = ''
    form.nombre = ''
    form.codn = null
    form.estado = 1
    dialogs.add = true
}

// Cerrar dialog de Adicionar
const closeAddDialog = () => {
    dialogs.add = false
}

// Manejar Adicionar
const handleAdd = () => {
    if (!form.codmat.trim()) {
        errorMsg('La sigla es requerida')
        return
    }
    if (!form.nombre.trim()) {
        errorMsg('El nombre es requerido')
        return
    }
    if (!form.codn) {
        errorMsg('El nivel es requerido')
        return
    }

    addMateria({ codmat: form.codmat, nombre: form.nombre, codn: form.codn, estado: 1 })
        .then((res) => {
            if (res.success) {
                successMsg('Materia adicionada exitosamente')
                closeAddDialog()
                queryMateriasTableFun()
            } else {
                errorMsg(res.msg || 'Error al adicionar la materia')
            }
        })
        .catch(() => {
            errorMsg('Error al adicionar la materia')
        })
}

// Abrir dialog de Modificar
const openEditDialog = (row) => {
    form.codmat = row.codmat
    form.nombre = row.nombre
    form.codn = row.codn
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
    if (!form.codn) {
        errorMsg('El nivel es requerido')
        return
    }

    editMateria({ codmat: form.codmat, nombre: form.nombre, codn: form.codn, estado: form.estado })
        .then((res) => {
            if (res.success) {
                successMsg('Materia modificada exitosamente')
                closeEditDialog()
                queryMateriasTableFun()
            } else {
                errorMsg(res.msg || 'Error al modificar la materia')
            }
        })
        .catch(() => {
            errorMsg('Error al modificar la materia')
        })
}

// Abrir dialog de Eliminar
const openDeleteDialog = (row) => {
    form.codmat = row.codmat
    form.nombre = row.nombre
    dialogs.delete = true
}

// Cerrar dialog de Eliminar
const closeDeleteDialog = () => {
    dialogs.delete = false
}

// Manejar Eliminar
const handleDelete = () => {
    deleteMateria(form.codmat)
        .then((res) => {
            if (res.success) {
                successMsg('Materia eliminada exitosamente')
                closeDeleteDialog()
                queryMateriasTableFun()
            } else {
                errorMsg(res.msg || 'Error al eliminar la materia')
            }
        })
        .catch(() => {
            errorMsg('Error al eliminar la materia')
        })
}

// Abrir dialog de Habilitar
const openRestoreDialog = (row) => {
    form.codmat = row.codmat
    form.nombre = row.nombre
    dialogs.restore = true
}

// Cerrar dialog de Habilitar
const closeRestoreDialog = () => {
    dialogs.restore = false
}

// Habilitar Materia
const handleRestore = () => {
    toggleEstadoMateria({ codmat: form.codmat, estado: 1 })
        .then((res) => {
            if (res.success) {
                successMsg('Materia habilitada exitosamente')
                closeRestoreDialog()
                queryMateriasTableFun()
            } else {
                errorMsg(res.msg || 'Error al habilitar la materia')
            }
        })
        .catch(() => {
            errorMsg('Error al habilitar la materia')
        })
}

// Gestión de Paralelos
const openParalelosDialog = (row) => {
    selectedMateria.codmat = row.codmat
    selectedMateria.nombre = row.nombre
    loadParalelosByMateria(row.codmat)
    dialogs.paralelos = true
}

const closeParalelosDialog = () => {
    dialogs.paralelos = false
    paralelosData.value = []
}

const loadParalelosByMateria = (codmat) => {
    getParalelosByMateria(codmat)
        .then((res) => {
            if (res.success) {
                paralelosData.value = res.data || []
            } else {
                errorMsg(res.msg || 'Error al cargar paralelos')
            }
        })
        .catch(() => {
            errorMsg('Error al cargar paralelos')
        })
}

const openAddParaleloDialog = () => {
    paraleloForm.codpar = null
    paraleloForm.gestion = new Date().getFullYear()
    dialogs.addParalelo = true
}

const closeAddParaleloDialog = () => {
    dialogs.addParalelo = false
}

const handleAddParalelo = () => {
    if (!paraleloForm.codpar) {
        errorMsg('El paralelo es requerido')
        return
    }
    if (!paraleloForm.gestion) {
        errorMsg('La gestión es requerida')
        return
    }

    addParaleloToMateria(selectedMateria.codmat, {
        codpar: paraleloForm.codpar,
        gestion: paraleloForm.gestion
    })
        .then((res) => {
            if (res.success) {
                successMsg('Paralelo agregado exitosamente')
                closeAddParaleloDialog()
                loadParalelosByMateria(selectedMateria.codmat)
            } else {
                errorMsg(res.msg || 'Error al agregar paralelo')
            }
        })
        .catch(() => {
            errorMsg('Error al agregar paralelo')
        })
}

const deleteParalelo = (row) => {
    Notify.create({
        message: `¿Está seguro de eliminar el paralelo ${row.nombreParalelo}?`,
        color: 'warning',
        position: 'center',
        actions: [
            {
                label: 'Cancelar',
                color: 'white',
                handler: () => { }
            },
            {
                label: 'Aceptar',
                color: 'white',
                handler: () => {
                    deleteParaleloFromMateria(selectedMateria.codmat, row.codpar, row.gestion)
                        .then((res) => {
                            if (res.success) {
                                successMsg('Paralelo eliminado exitosamente')
                                loadParalelosByMateria(selectedMateria.codmat)
                            } else {
                                errorMsg(res.msg || 'Error al eliminar paralelo')
                            }
                        })
                        .catch(() => {
                            errorMsg('Error al eliminar paralelo')
                        })
                }
            }
        ]
    })
}

onMounted(() => {
    queryMateriasTableFun()
    loadNivelesList()
    loadParalelosList()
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
