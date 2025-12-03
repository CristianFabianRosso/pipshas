<template>
  <div class="q-pa-md">
    <!-- Barra de Búsqueda y Filtros -->
    <div class="q-mb-md">
      <div class="row q-gutter-md">
        <q-input
          v-model="state.blurry"
          filled
          dense
          placeholder="Buscar por materia o profesor..."
          style="min-width: 300px"
          @keyup.enter="queryDictaTableFun"
        >
          <template v-slot:append>
            <q-icon name="search" />
          </template>
        </q-input>

        <q-select
          v-model="state.nivelFilter"
          filled
          dense
          emit-value
          map-options
          :options="nivelesList"
          option-value="codn"
          option-label="nombre"
          label="Nivel"
          clearable
          style="min-width: 200px"
          @update:model-value="queryDictaTableFun"
        />

        <q-select
          v-model="state.statusFilter"
          filled
          dense
          emit-value
          map-options
          :options="statusOptions"
          label="Filtrar por Estado"
          style="min-width: 200px"
          @update:model-value="queryDictaTableFun"
        />

        <q-btn 
          color="primary" 
          label="Buscar" 
          icon="search"
          @click="queryDictaTableFun"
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
          label="Nueva Asignación" 
          icon="add" 
          @click="openAddDialog"
        />
      </div>
    </div>

    <q-table
      class="my-sticky-header-column-table"
      flat bordered
      title="Gestión Asignación Materias-Profesor"
      color="primary"
      table-class="text-grey-8"
      table-header-class="text-brown"
      :rows="state.tableData"
      :columns="columns"
      row-key="id"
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
                flat 
                dense 
                color="negative" 
                icon="delete" 
                @click="openDeleteDialog(props.row)"
                size="sm"
              >
                <q-tooltip>Eliminar</q-tooltip>
              </q-btn>
            </q-td>
          </template>
        </q-table>

        <!-- Dialog para Adicionar -->
        <q-dialog v-model="dialogs.add" persistent>
          <q-card style="min-width: 500px">
            <q-card-section>
              <div class="text-h6">Asignación de Materias-Profesor</div>
            </q-card-section>

            <q-card-section>
              <q-select
                v-model="selectedMateriaParalelo"
                :options="materiaParaleloOptions"
                option-label="label"
                label="Nivel - Materias - Paralelos"
                filled
                use-input
                input-debounce="0"
                @filter="filterMateriaParalelo"
                :rules="[val => !!val || 'La materia y paralelo son requeridos']"
                class="q-mb-md"
              >
                <template v-slot:no-option>
                  <q-item>
                    <q-item-section class="text-grey">
                      No hay resultados
                    </q-item-section>
                  </q-item>
                </template>
              </q-select>

              <q-select
                v-model="form.ids"
                :options="profesoresList"
                option-value="idusuario"
                option-label="nombreCompleto"
                emit-value
                map-options
                label="Profesor"
                filled
                :rules="[val => !!val || 'El profesor es requerido']"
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
          <q-card style="min-width: 500px">
            <q-card-section>
              <div class="text-h6">Modificar Asignación Materias Profesor</div>
            </q-card-section>

            <q-card-section>
              <q-select
                v-model="selectedMateriaParaleloEdit"
                :options="materiaParaleloOptions"
                option-label="label"
                label="Nivel-Materias - Paralelos"
                filled
                use-input
                input-debounce="0"
                @filter="filterMateriaParalelo"
                :rules="[val => !!val || 'La materia y paralelo son requeridos']"
                class="q-mb-md"
              >
                <template v-slot:no-option>
                  <q-item>
                    <q-item-section class="text-grey">
                      No hay resultados
                    </q-item-section>
                  </q-item>
                </template>
              </q-select>

              <q-select
                v-model="form.ids"
                :options="profesoresList"
                option-value="idusuario"
                option-label="nombreCompleto"
                emit-value
                map-options
                label="Profesor"
                filled
                :rules="[val => !!val || 'El profesor es requerido']"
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
              <div class="text-h6">¿Seguro de Eliminar Asignación?</div>
            </q-card-section>

            <q-card-section>
              ¿Está seguro de eliminar la asignación?
            </q-card-section>

            <q-card-actions align="right">
              <q-btn flat label="Cancelar" color="primary" @click="closeDeleteDialog" />
              <q-btn flat label="Aceptar" color="negative" @click="handleDelete" />
            </q-card-actions>
        </q-card>
      </q-dialog>
   
  </div>
</template>
<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { 
  queryDictaTable, 
  addDicta, 
  editDicta, 
  deleteDicta,
  getNivelesList,
  getMapaByNivel,
  getParalelosByMateria,
  getProfesoresList
} from '../../api/dicta/dicta'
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
    nivelFilter: null,
    typeFilter: '',
})

// ESTADO DE LOS DIALOGS
const dialogs = reactive({
    add: false,
    edit: false,
    delete: false
})

// FORMULARIO
const form = reactive({
    codpar: null,
    codp: 1, // Por defecto 1
    codmat: '',
    gestion: new Date().getFullYear(),
    ids: null
})

// Datos originales para edición
const originalData = reactive({
    codpar: null,
    codp: 1,
    codmat: '',
    gestion: null
})

// Listas para selects
const nivelesList = ref([])
const materiasList = ref([])
const paralelosPorMateria = ref({})
const profesoresList = ref([])
const materiaParaleloOptions = ref([])
const materiaParaleloOptionsFull = ref([])

// Selección combinada de materia-paralelo
const selectedMateriaParalelo = ref(null)
const selectedMateriaParaleloEdit = ref(null)

const columns = [
    { name: 'nombreNivel', label: 'Nivel', align: 'center', field: 'nombreNivel', sortable: true },
    { name: 'nombreMateria', label: 'Materia', align: 'left', field: 'nombreMateria', sortable: true },
    { name: 'nombreParalelo', label: 'Paralelo', align: 'center', field: 'nombreParalelo', sortable: true },
    { name: 'nombreProfesor', label: 'Profesor', align: 'left', field: 'nombreProfesor', sortable: true },
    { name: 'gestion', label: 'Gestión', align: 'center', field: 'gestion', sortable: true },
    { name: 'estado', label: 'Estado', align: 'center', field: 'estado', sortable: true },
    { name: 'acciones', label: 'Acciones', align: 'center', field: 'acciones' }
]

const visibleColumns = ref(['nombreNivel', 'nombreMateria', 'nombreParalelo', 'nombreProfesor', 'gestion', 'estado', 'acciones'])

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

// Limpiar filtros
const clearFilters = () => {
    state.blurry = ''
    state.statusFilter = null
    state.nivelFilter = null
    state.current = 1
    queryDictaTableFun()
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

const loadMateriasList = async () => {
    try {
        const res = await getMapaByNivel()
        if (res.success) {
            materiasList.value = res.data.records || []
            // Cargar paralelos para cada materia
            for (const materia of materiasList.value) {
                await loadParalelosByMateria(materia.codmat)
            }
            buildMateriaParaleloOptions()
        }
    } catch (error) {
        errorMsg('Error al cargar lista de materias')
    }
}

const loadParalelosByMateria = async (codmat) => {
    try {
        const res = await getParalelosByMateria(codmat)
        if (res.success) {
            paralelosPorMateria.value[codmat] = res.data || []
        }
    } catch (error) {
        console.error('Error al cargar paralelos de materia', codmat)
    }
}

const buildMateriaParaleloOptions = () => {
    const options = []
    materiasList.value.forEach(materia => {
        const paralelos = paralelosPorMateria.value[materia.codmat] || []
        paralelos.forEach(paralelo => {
            if (paralelo.estado === 1) {
                options.push({
                    label: `${materia.nombreNivel} - ${materia.nombre} - ${paralelo.nombreParalelo} (${paralelo.gestion})`,
                    codmat: materia.codmat,
                    codpar: paralelo.codpar,
                    codp: 1, // Valor fijo
                    gestion: paralelo.gestion
                })
            }
        })
    })
    materiaParaleloOptionsFull.value = options
    materiaParaleloOptions.value = options
}

const filterMateriaParalelo = (val, update) => {
    update(() => {
        if (val === '') {
            materiaParaleloOptions.value = materiaParaleloOptionsFull.value
        } else {
            const needle = val.toLowerCase()
            materiaParaleloOptions.value = materiaParaleloOptionsFull.value.filter(
                v => v.label.toLowerCase().indexOf(needle) > -1
            )
        }
    })
}

const loadProfesoresList = () => {
    getProfesoresList()
        .then((res) => {
            if (res.success) {
                const profesores = res.data.records || []
                profesoresList.value = profesores.map(p => ({
                    ...p,
                    nombreCompleto: `${p.nombre} ${p.ap || ''} ${p.am || ''}`.trim()
                }))
            }
        })
        .catch(() => {
            errorMsg('Error al cargar lista de profesores')
        })
}

// Funcion principal para consultar la tabla
const queryDictaTableFun = () => {
    const params = {
        blurry: state.blurry,
        size: state.size,
        currentPage: state.current,
        status: state.statusFilter,
        codn: state.nivelFilter,
        type: state.typeFilter === '' ? null : state.typeFilter,
    }
    queryDictaTable(params)
        .then((res) => {
            if (res.success) {
                state.tableData = res.data.records
                state.total = res.data.total
                pagination.value.page = state.current
                pagination.value.rowsPerPage = state.size
                pagination.value.rowsNumber = res.data.total
            } else {
                errorMsg(res.msg || 'Error al cargar los datos de asignaciones.')
            }
        })
        .catch(() => {
            errorMsg('Error al cargar los datos')
        })
}

// Abrir dialog de Adicionar
const openAddDialog = () => {
    selectedMateriaParalelo.value = null
    form.ids = null
    form.codp = 1
    form.gestion = new Date().getFullYear()
    dialogs.add = true
}

// Cerrar dialog de Adicionar
const closeAddDialog = () => {
    dialogs.add = false
}

// Manejar Adicionar
const handleAdd = () => {
    if (!selectedMateriaParalelo.value) {
        errorMsg('Debe seleccionar una materia y paralelo')
        return
    }
    if (!form.ids) {
        errorMsg('El profesor es requerido')
        return
    }

    const dictaData = {
        codmat: selectedMateriaParalelo.value.codmat,
        codpar: selectedMateriaParalelo.value.codpar,
        codp: selectedMateriaParalelo.value.codp,
        gestion: selectedMateriaParalelo.value.gestion,
        ids: form.ids
    }

    addDicta(dictaData)
        .then((res) => {
            if (res.success) {
                successMsg('Asignación adicionada exitosamente')
                closeAddDialog()
                queryDictaTableFun()
            } else {
                errorMsg(res.msg || 'Error al adicionar la asignación')
            }
        })
        .catch(() => {
            errorMsg('Error al adicionar la asignación')
        })
}

// Abrir dialog de Modificar
const openEditDialog = (row) => {
    // Guardar datos originales
    originalData.codpar = row.codpar
    originalData.codp = row.codp
    originalData.codmat = row.codmat
    originalData.gestion = row.gestion
    
    // Buscar la opción correspondiente
    const option = materiaParaleloOptionsFull.value.find(
        opt => opt.codmat === row.codmat && 
               opt.codpar === row.codpar && 
               opt.gestion === row.gestion
    )
    selectedMateriaParaleloEdit.value = option || null
    
    form.ids = row.ids
    dialogs.edit = true
}

// Cerrar dialog de Modificar
const closeEditDialog = () => {
    dialogs.edit = false
}

// Manejar Modificar
const handleEdit = () => {
    if (!selectedMateriaParaleloEdit.value) {
        errorMsg('Debe seleccionar una materia y paralelo')
        return
    }
    if (!form.ids) {
        errorMsg('El profesor es requerido')
        return
    }

    const editData = {
        oldDicta: {
            codmat: originalData.codmat,
            codpar: originalData.codpar,
            codp: originalData.codp,
            gestion: originalData.gestion
        },
        newDicta: {
            codmat: selectedMateriaParaleloEdit.value.codmat,
            codpar: selectedMateriaParaleloEdit.value.codpar,
            codp: selectedMateriaParaleloEdit.value.codp,
            gestion: selectedMateriaParaleloEdit.value.gestion,
            ids: form.ids
        }
    }

    editDicta(editData)
        .then((res) => {
            if (res.success) {
                successMsg('Asignación modificada exitosamente')
                closeEditDialog()
                queryDictaTableFun()
            } else {
                errorMsg(res.msg || 'Error al modificar la asignación')
            }
        })
        .catch(() => {
            errorMsg('Error al modificar la asignación')
        })
}

// Abrir dialog de Eliminar
const openDeleteDialog = (row) => {
    form.codmat = row.codmat
    form.codpar = row.codpar
    form.codp = row.codp
    form.gestion = row.gestion
    dialogs.delete = true
}

// Cerrar dialog de Eliminar
const closeDeleteDialog = () => {
    dialogs.delete = false
}

// Manejar Eliminar
const handleDelete = () => {
    deleteDicta(form.codpar, form.codp, form.codmat, form.gestion)
        .then((res) => {
            if (res.success) {
                successMsg('Asignación eliminada exitosamente')
                closeDeleteDialog()
                queryDictaTableFun()
            } else {
                errorMsg(res.msg || 'Error al eliminar la asignación')
            }
        })
        .catch(() => {
            errorMsg('Error al eliminar la asignación')
        })
}

onMounted(async () => {
    loadNivelesList()
    await loadMateriasList()
    loadProfesoresList()
    queryDictaTableFun()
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
