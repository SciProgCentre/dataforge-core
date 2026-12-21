# Changelog

## Unreleased

### Added

### Changed

### Deprecated

### Removed

### Fixed

### Security

## 0.13.1 - 2026-12-21

### Added

- Meta extensions for instant and duration values.

### Changed

- Kotlin 2.5 and KAR distribution.

### Fixed

- JsonArray round trip representation in meta.
- getIndexedList extensions moved from `names` to `meta` package (compatibility methods left where they are).

## 0.13.0 - 2026-11-20

### Added

- Docs for tables-kt
- Value extensions for instant and durations. Add meta providers for instant and duration values.
- `instant` and `duration` property delegates for `MetaProvider` and `MutableMetaProvider`
- `Meta.getIndexedList(name: String)` extension function
- `rowFlow()` stream method for `Rows` and `Table`
- `monitorCycle` parameter in `FileDataTree` to configure directory polling interval

### Changed

- Signigicant refactorting of tables-kt
- Replace yamlkt with kotaml
- Refactor `Logger` and `LogManager` to use `Logger.Level` enum and support optional logging `source`

### Fixed

- Error management for FileDataTree. There is an optional flag to log errors instead of failing.
- Front matter reading exception handling for empty file
- Reject non-string list values for native enum choices
- Validate string values against native enum choices, including lists
- Return null when a native enum value belongs to another enum type
- Allow empty byte-array binary reads and validate read ranges relative to the current view
- Find metadata files by filename prefix and close directory streams in metadata readers
- Include null in descriptors derived from nullable primitive and enum serializers
- Preserve explicit descriptors in serializable converters
- Return null from enum readers and delegates when the value is not a member of the enum
- Fix copying a data tree without a prefix

## 0.12.0 - 2026-09-10

### Changed

- Tables-kt-csv update to kotlin-csv 2.0
- **BREAKING** MutableMeta.put infix functions are moved to context receiver extensions

### Fixed

- Bug in json array that made it reconstruct ignoring child elements

## 0.11.1 - 2026-07-18

### Added

- Separate methods to build and derive contexts

### Changed

- Context builders accept string instead of names

### Fixed

- Return context derivation to buildContext
- Type derivation and handling in MetaDescriptor

## 0.11.0 - 2026-07-12

### Added

- Serial descriptor builder based on
- Rows to envelope converter
- Validation for MetaSpec
- Detailed Meta validation result
- Plugin-based serialization capability to context
- Documentation and safety for Tables-kt-dataframe
- Ability to unwrap NamedData

### Changed

- **BREAKING** Refactor Tables text API.
- Change context `modify` to context `deriveContext` and add modification suffix as parameter.
- Updated Exposed in tables to 1.0.0
- **BREAKING** DataTree builders refactor.
- **BREAKING** filter data by type separated from branch by type.
- **BREAKING** Data builders use `put` instead of `data`. Use `putValue` for static values and `value` for root value.
- Include flag to include file extensions into FileDataTree node names.

### Deprecated

- `String.asName` is deprecated in favor of `Name.of()`

### Removed

- String name pattern is replaced by a class-based name pattern

### Fixed

- Meta validation for multiple list values with `allowedValues` and `multiple` turned on.
- DataTree filter bug

## 0.10.3 - 2026-01-14

### Changed

- **BREAKING** DataTree builders refactor.
- Introduce DynamicDataBuilder to combine immediate write and updates.
- Tables-kt follows DataForge versioning.

## 0.10.2 - 2025-12-17

### Added

- Move Tables-kt to DataForge repository
- Json schema support for MetaDescriptor.

### Changed

- **BREAKING** `Context.request(plugin)` now has nullable parameter null means taking existing plugin with any
  configuration.

### Fixed

- Some bugs in name parsing and validation.

## 0.10.1 - 2025-02-23

### Added

- Relax requirements for `withDefault` and `view`. Now they could be used with `MutableMetaProvider`
- Add `MutableMetaProvider` to `MutableMeta` converter `asMutableMeta`.

### Changed

- Implementation of `Meta::withDefault`
- `scheme` extension limited to `MutableMeta` to avoid resolution ambiguity with `Scheme`

### Fixed

- Incorrect work of `MetaWithDefault::getValue`
- Incorrect work of scheme delegate

## 0.10.0 - 2025-01-19

### Added

- Coroutine exception logging in context
- `ObservableMutableMetaSerializer`
- `MutableMetaView` - a Meta wrapper that creates nodes only when its or its children are changed.

### Changed

- Simplify inheritance logic in `MutableTypedMeta`
- Full rework of `DataTree` and associated interfaces (`DataSource`, `DataSink`, etc.).
- Filter data by type is moved from `dataforge-data` to `dataforge-workspace` to avoid reflection dependency.

### Deprecated

- MetaProvider `spec` is replaced by `readable`. `listOfSpec` replaced with `listOfReadable`

### Removed

- Remove implicit io format resolver in `IOPlugin` and `FileWorkspaceCache`. There are no guarantees that only one
  format is present in the contrxt for each type.
- Dependencies on `atomicfu` and `kotlin.reflect` from dataforge-data to improve performance.

### Fixed

- Fixed NameToken parsing.
- Top level string list meta conversion.

## 0.9.0 - 2024-06-04

### Added

- Custom CoroutineContext during `Context` creation.

### Changed

- Kotlin 2.0
- `MetaSpec` renamed to `MetaReader`. MetaSpec is now reserved for builder-based generation of meta descriptors.
- Add self-type for Meta. Remove unsafe cast method for meta instances.

### Removed

- Automatic descriptors for schema. It is not possible to implement them without heavy reflection.

## 0.8.2 - 2024-04-27

### Added

- Name index comparator
- Specialized ByteArrayValue

### Changed

- DataSink `branch` is replaced with `putAll` to avoid confusion with DataTree methods
- Meta delegate now uses a specific class that has a descriptor

### Fixed

- `listOfScheme` and `listOfConvertable` delegates provides correct items order.
- Scheme meta setter works with proper sub-branch.
- NameToken.parse improper work with indices.
- Proper data handling for cache.

## 0.8.0 - 2024-02-03

### Added

- Wasm artifacts
- Add automatic MetaConverter for serializeable objects
- Add Meta and MutableMeta delegates for convertable and serializeable
- Meta mapping for data.

### Changed

- Descriptor `children` renamed to `nodes`
- `MetaConverter` now inherits `MetaSpec` (former `Specifiction`). So `MetaConverter` could be used more universally.
- Meta copy and modification now use lightweight non-observable meta builders.
- Full refactor of Data API. DataTree now works similar to Meta: contains optional anonymous root element and data
  items. Updates are available for `ObservaleDataSource` and `ObservableDataTree` variants.

### Deprecated

- `node(key,converter)` in favor of `serializable` delegate

### Fixed

- Partially fixed a bug with `MutableMeta` observable wrappers.
- `valueSequence` now include root value. So `meta.update` works properly.

## 0.7.0 - 2023-11-26

### Added

- Obligatory `type: KType` and `descriptor` property for `MetaConverters`
- Added separate `Meta`, `SealedMeta` and `ObservableMutableMeta` builders.

### Changed

- Meta converter `metaToObject` returns a non-nullable type. Additional method `metaToObjectOrNull` for nullable return.
- Kotlin 1.9.20.
- Migrated from ktor-io to kotlinx-io.
- `MutableMeta` builder now returns a simplified version of meta that does not hold listeners.
- More concise names for read/write methods in IO.
- Remove unnecessary confusion with `get`/`getMeta` by removing `getMeta` from the interface.

### Deprecated

- `String.parseValue` is replaced with `Value.parse`

### Fixed

- Memory leak in SealedMeta builder

## 0.6.2 - 2023-07-29

### Changed

- Meta to Json serializer now serializes a single item with index as an array. It is important for plotly integration.
- Meta to Json serializes Meta without children a value as literal or array instead of an object with `@value` field.

## 0.6.1 - 2023-03-31

### Added

- File cache for workspace
- Smart task metadata transformation for workspace
- Add `readOnly` property to descriptors
- Add `specOrNull` delegate to meta and Scheme
- Suspended read methods to the `Binary`
- Synchronously accessed `meta` to all `DataSet`s
- More fine-grained types in Action builders.

### Changed

- `Name::replaceLast` API
- `PluginFactory` no longer requires plugin class
- Collection<Named> toMap -> associateByName
- Simplified `DFTL` envelope format. Closing symbols are unnecessary. Properties are discontinued.
- Meta `get` method allows nullable receiver
- `withDefault` functions do not add new keys to meta children and are consistent.
- `dataforge.meta.values` package is merged into `dataforge.meta` for better star imports
- Kotlin 1.8.20
- `Factory` is now `fun interface` and uses `build` instead of `invoke`. `invoke moved to an extension.
- KTor 2.0
- DataTree `items` call is blocking.
- DataSet `getData` is no longer suspended and renamed to `get`
- DataSet operates with sequences of data instead of flows
- PartialEnvelope uses `Int` instead `UInt`.
- `ActiveDataSet` renamed to `DataSource`
- `selectOne`->`getByType`
- Data traversal in `DataSet` is done via iterator
- Remove all unnecessary properties for `IOFormat`
- Separate interfaces for `IOReader` and `IOWriter`

### Deprecated

- Context.fetch -> Context.request

### Fixed

- `readDataDirectory` does not split names with dots
- Front matter reader does not crash on non-UTF files
- Meta file name in readMeta from directory
- Tagless and FrontMatter envelope partial readers fix.

## 0.5.2

### Added

- Yaml plugin
- Partial fix to #53

### Fixed

- MutableMetaImpl attachment and checks
- Listeners in observable meta are replaced by lists
- JS number comparison bug.

## 0.5.0

### Added

- Experimental `listOfSpec` delegate.

### Changed

- **API breaking** Config is deprecated, use `ObservableMeta` instead.
- **API breaking** Descriptor no has a member property `defaultValue` instead of `defaultItem()` extension. It caches
  default value state on the first call. It is done because computing default on each call is too expensive.
- Kotlin 1.5.10
- Build tools 0.10.0
- Relaxed type restriction on `MetaConverter`. Now nullables are available.
- **Huge API-breaking refactoring of Meta**. Meta now can have both value and children. There is only one kind of
  descriptor now.
- **API breaking** `String.toName()` is replaced by `Name.parse()`
- **API breaking** Configurable`config` changed to `meta`

### Removed

- `Config`
- Public PluginManager mutability
- Tables and tables-exposed moved to the separate project `tables.kt`
- BinaryMetaFormat. Use CBOR encoding instead

### Fixed

- Proper json array index treatment.
- Proper json index for single-value array.

## 0.4.0

### Added

- LogManager plugin
- dataforge-context API dependency on SLF4j
- Context `withEnv` and `fetch` methods to manipulate plugins without changing plugins after creation.
- Split `ItemDescriptor` into builder and read-only part

### Changed

- Kotlin-logging moved from common to JVM and JS. Replaced by console for native.
- Package changed to `space.kscience`
- Scheme made observable
- Global context is a variable (the singleton is hidden and will be deprecated in future)
- Kotlin 1.5
- Added blank builders for children context.
- Refactor loggers

### Deprecated

- Direct use of PluginManager

### Removed

- Common dependency on Kotlin-logging
- Kotlinx-io fork dependency. Replaced by Ktor-io.

### Fixed

- Scheme properties properly handle children property change.

## 0.3.0

### Added

- Yaml meta format based on yaml.kt
- `Path` builders
- Special ValueType for lists
- `copy` method to descriptors
- Multiplatform yaml meta

### Changed

- `ListValue` and `DoubleArrayValue` implement `Iterable`.
- Changed the logic of `Value::isList` to check for type instead of size
- `Meta{}` builder made inline
- Moved `Envelope` builder to a top level function. Companion invoke is deprecated.
- Context logging moved to the extension
- `number` and `string` methods on `Value` moved to extensions (breaking change)
- \[Major breaking change\] Schemes and configurables us `MutableItemProvider` instead of `Config`
- \[Major breaking change\] `MetaItem` renamed to `TypedMetaItem` and `MetaItem` is now an alias for `TypedMetaItem<*>`
- \[Major breaking change\] Moved `NodeItem` and `ValueItem` to a top level
- Plugins are removed from Context constructor and added lazily in ContextBuilder
- \[Major breaking change\] Full refactor of DataTree/DataSource
- \[Major Breaking change\] Replace KClass with KType in data. Remove direct access to constructors with types.

## 0.2.0

### Changed

- Context content resolution refactor
- Kotlin 1.4.10 (build tools 0.6.0)
- Empty query in Name is null instead of ""
- Provider provides an empty map instead of error by default
- Hidden delegates hierarchy in favor of stdlib properties
- Removed io depdendency from `dataforge-output`. Replaced Output by Appendable.
- Configurable is no longer MutableItemProvider. All functionality moved to Scheme.

### Deprecated

- Context activation API
- TextRenderer

### Removed

- Functional server prototype
- `dataforge-output` module

### Fixed

- Global context CoroutineScope resolution
- Library mode compliance
