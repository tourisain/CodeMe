package com.tourisain.codeme.editor

/**
 * A compact language registry. We keep the metadata here instead of a giant
 * `when` in the editor: extensions, comment syntax, case rules and a useful
 * keyword set. Unknown files fall back to content heuristics.
 */
enum class CodeLanguage(
    val label: String,
    val family: Family,
    val extensions: String,
    private val keywordSource: String = "",
    private val lineCommentSource: String? = null,
    private val blockComment: Pair<String, String>? = null,
    val caseInsensitive: Boolean = false,
    val lineCommentAtLineStart: Boolean = false
) {
    KOTLIN("Kotlin", Family.GENERIC, "kt kts",
        "as break class continue data do else false for fun if in interface is null object package return sealed super this throw true try typealias val var when while by catch constructor delegate dynamic field file finally get import init param property receiver set setparam where actual abstract annotation companion const crossinline enum expect external final infix inline inner internal lateinit noinline open operator out override private protected public reified suspend tailrec vararg context value",
        "//", "/*" to "*/"),
    JAVA("Java", Family.GENERIC, "java",
        "abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null var record sealed permits yield",
        "//", "/*" to "*/"),
    JAVASCRIPT("JavaScript", Family.GENERIC, "js mjs cjs jsx",
        "async await break case catch class const continue debugger default delete do else export extends false finally for function if import in instanceof let new null of return super switch this throw true try typeof undefined var void while with yield enum implements interface package private protected public static",
        "//", "/*" to "*/"),
    TYPESCRIPT("TypeScript", Family.GENERIC, "ts tsx mts cts",
        "any as async await boolean break case catch class const constructor continue declare default delete do else enum export extends false finally for from function get if implements import in infer instanceof interface is keyof let module namespace never new null number object of override private protected public readonly require return satisfies set static string super switch symbol this throw true try type typeof undefined unique unknown var void while with yield",
        "//", "/*" to "*/"),
    PYTHON("Python", Family.GENERIC, "py pyw pyi",
        "and as assert async await break class continue def del elif else except False finally for from global if import in is lambda None nonlocal not or pass raise return True try while with yield match case self",
        "#"),
    C("C", Family.GENERIC, "c h",
        "auto break case char const continue default do double else enum extern float for goto if inline int long register restrict return short signed sizeof static struct switch typedef union unsigned void volatile while true false NULL bool",
        "//", "/*" to "*/"),
    CPP("C++", Family.GENERIC, "cpp cc cxx hpp hh hxx c++",
        "alignas alignof and and_eq asm atomic_cancel atomic_commit atomic_noexcept auto bitand bitor bool break case catch char char8_t char16_t char32_t class compl concept const consteval constexpr constinit const_cast continue co_await co_return co_yield decltype default delete do double dynamic_cast else enum explicit export extern false float for friend goto if inline int long mutable namespace new noexcept not not_eq nullptr operator or or_eq private protected public reflexpr register reinterpret_cast requires return short signed sizeof static static_assert static_cast struct switch synchronized template this thread_local throw true try typedef typeid typename union unsigned using virtual void volatile wchar_t while xor xor_eq",
        "//", "/*" to "*/"),
    CSHARP("C#", Family.GENERIC, "cs",
        "abstract as base bool break byte case catch char checked class const continue decimal default delegate do double else enum event explicit extern false finally fixed float for foreach goto if implicit in int interface internal is lock long namespace new null object operator out override params private protected public readonly ref return sbyte sealed short sizeof stackalloc static string struct switch this throw true try typeof uint ulong unchecked unsafe ushort using virtual void volatile while var record init required",
        "//", "/*" to "*/"),
    GO("Go", Family.GENERIC, "go",
        "break case chan const continue default defer else fallthrough for func go goto if import interface map package range return select struct switch type var true false nil iota",
        "//", "/*" to "*/"),
    RUST("Rust", Family.GENERIC, "rs",
        "as async await break const continue crate dyn else enum extern false fn for if impl in let loop match mod move mut pub ref return self Self static struct super trait true type unsafe use where while union macro macro_rules",
        "//", "/*" to "*/"),
    SWIFT("Swift", Family.GENERIC, "swift",
        "associatedtype class deinit enum extension fileprivate func import init inout internal let open operator private protocol public rethrows static struct subscript typealias var break case continue default defer do else fallthrough for guard if in repeat return switch where while as Any catch false is nil super self Self throw throws true try async await some any",
        "//", "/*" to "*/"),
    OBJC("Objective-C", Family.GENERIC, "mm",
        "auto break case char const continue default do double else enum extern float for goto if inline int long register restrict return short signed sizeof static struct switch typedef union unsigned void volatile while @interface @implementation @end @property @synthesize @protocol @class @selector @try @catch @finally @autoreleasepool @synchronized self super nil YES NO",
        "//", "/*" to "*/"),
    PHP("PHP", Family.GENERIC, "php phtml php3 php4 php5",
        "abstract and array as break callable case catch class clone const continue declare default do echo else elseif empty enddeclare endfor endforeach endif endswitch endwhile eval exit extends final finally fn for foreach function global goto if implements include include_once instanceof insteadof interface isset list match namespace new or print private protected public readonly require require_once return static switch throw trait try unset use var while xor yield true false null",
        "//|#", "/*" to "*/"),
    RUBY("Ruby", Family.GENERIC, "rb rake gemspec",
        "BEGIN END alias and begin break case class def defined do else elsif end ensure false for if in module next nil not or redo rescue retry return self super then true undef unless until when while yield require attr_accessor attr_reader attr_writer private protected public",
        "#"),
    PERL("Perl", Family.GENERIC, "pl pm t",
        "my our local use no package sub if elsif else unless while until for foreach do last next redo return die warn print printf open close read write chomp chop split join map grep sort keys values each exists delete defined undef bless ref scalar array hash",
        "#"),
    LUA("Lua", Family.GENERIC, "lua",
        "and break do else elseif end false for function goto if in local nil not or repeat return then true until while",
        "--", "--[[" to "]]"),
    R("R", Family.GENERIC, "r rmd",
        "if else repeat while function for in next break TRUE FALSE NULL Inf NaN NA library require return paste print cat data.frame list vector matrix",
        "#"),
    MATLAB("MATLAB", Family.GENERIC, "m",
        "break case catch classdef continue else elseif end for function global if otherwise parfor persistent return switch try while true false NaN Inf pi disp fprintf plot zeros ones size length numel",
        "%", "%{" to "%}"),
    JULIA("Julia", Family.GENERIC, "jl",
        "baremodule begin break catch const continue do else elseif end export finally for function global if import let local macro module quote return struct try using while true false nothing missing",
        "#", "#=" to "=#"),
    SCALA("Scala", Family.GENERIC, "scala sc",
        "abstract case catch class def do else extends false final finally for forSome if implicit import lazy match new null object override package private protected return sealed super this throw trait true try type val var while with yield given enum export",
        "//", "/*" to "*/"),
    GROOVY("Groovy", Family.GENERIC, "groovy gvy",
        "abstract as assert break case catch class const continue def default do else enum extends false final finally for goto if implements import in instanceof interface native new null package private protected public return static super switch synchronized this throw throws trait true try var void volatile while",
        "//", "/*" to "*/"),
    DART("Dart", Family.GENERIC, "dart",
        "abstract as assert async await break case catch class const continue covariant default deferred do dynamic else enum export extends extension external factory false final finally for Function get hide if implements import in interface is late library mixin new null on operator part required rethrow return set show static super switch sync this throw true try typedef var void while with yield",
        "//", "/*" to "*/"),
    HASKELL("Haskell", Family.GENERIC, "hs lhs",
        "case class data default deriving do else if import in infix infixl infixr instance let module newtype of then type where forall foreign hiding qualified as true false",
        "--", "{-" to "-}"),
    ELIXIR("Elixir", Family.GENERIC, "ex exs",
        "after alias and case catch cond def defcallback defdelegate defexception defimpl defmacro defmodule defp defprotocol defstruct do else end fn for if import in match nil not or quote raise receive require rescue reraise super throw true try unless unquote use when with false",
        "#"),
    ERLANG("Erlang", Family.GENERIC, "erl hrl",
        "after and andalso band begin bnot bor bsl bsr bxor case catch cond div end fun if let not of or orelse receive rem try when xor module export import record behaviour",
        "%"),
    CLOJURE("Clojure", Family.GENERIC, "clj cljs cljc edn",
        "def defn defmacro defmulti defmethod defprotocol defrecord deftype ns let fn if do loop recur when cond case try catch finally throw new set! quote var import require use in-ns",
        ";"),
    LISP("Lisp", Family.GENERIC, "lisp lsp cl el",
        "defun defmacro defvar defparameter defconstant setf let let* if cond when unless loop do progn lambda function car cdr cons list append map foreach quote eval",
        ";"),
    SCHEME("Scheme", Family.GENERIC, "scm ss",
        "define lambda if cond case let let* letrec begin do set! quote quasiquote unquote and or not car cdr cons list append map for-each display newline",
        ";"),
    OCAML("OCaml", Family.GENERIC, "ml mli",
        "and as assert begin class constraint do done downto else end exception external false for fun function functor if in include inherit initializer lazy let match method module mutable new object of open or private rec sig struct then to true try type val virtual when while with",
        null, "(*" to "*)"),
    FSHARP("F#", Family.GENERIC, "fs fsi fsx",
        "abstract and as assert base begin class default delegate do done downcast downto elif else end exception extern false finally for fun function global if in inherit inline interface internal lazy let match member module mutable namespace new null of open or override private public rec return sig static struct then to true try type upcast use val void when while with yield",
        "//", "(*" to "*)"),
    PASCAL("Pascal", Family.GENERIC, "pas pp dpr",
        "and array begin case const div do downto else end file for function goto if in label mod nil not of or packed procedure program record repeat set then to type until var while with",
        "//", "{" to "}", true),
    VISUAL_BASIC("Visual Basic", Family.GENERIC, "vb vbs bas frm",
        "AddHandler AddressOf Alias And AndAlso As Boolean ByRef Byte ByVal Call Case Catch CBool CByte CChar CDate CDbl CDec Char CInt Class CLng CObj Const Continue CSByte CShort CSng CStr CType CUInt CULng CUShort Date Decimal Declare Default Delegate Dim DirectCast Do Double Each Else ElseIf End Enum Erase Error Event Exit False Finally For Friend Function Get GetType Global GoSub GoTo Handles If Implements Imports In Inherits Integer Interface Is Let Lib Like Long Loop Me Mod Module MustInherit MustOverride MyBase MyClass Namespace Narrowing New Next Not Nothing Object Of On Operator Option Optional Or OrElse Out Overloads Overridable Overrides ParamArray Partial Private Property Protected Public RaiseEvent ReadOnly ReDim REM RemoveHandler Resume Return SByte Select Set Shadows Shared Short Single Static Step Stop String Structure Sub SyncLock Then Throw To True Try TryCast TypeOf UInteger ULong UShort Using Variant Wend When While Widening With WithEvents WriteOnly Xor",
        "'", null, true),
    POWERSHELL("PowerShell", Family.GENERIC, "ps1 psm1 psd1",
        "begin break catch class continue data define do dynamicparam else elseif end enum exit filter finally for foreach from function hidden if in param process return static switch throw trap try until using var while workflow parallel sequence",
        "#", "<#" to "#>", true),
    BATCH("Batch", Family.GENERIC, "bat cmd",
        "call cd chdir cls copy date del dir echo else endlocal errorlevel exist exit for goto if in mkdir move not pause popd pushd rem ren rename rmdir set setlocal shift start time title type ver verify vol",
        "REM|::", null, true, true),
    SHELL("Shell", Family.GENERIC, "sh bash zsh fish ksh",
        "if then else elif fi for while until do done case esac function in select time return exit export local readonly declare typeset unset shift trap set echo printf read cd pwd test alias unalias source",
        "#"),
    SQL("SQL", Family.GENERIC, "sql",
        "select from where insert into values update set delete create table alter drop join left right inner outer on group by order having limit offset as and or not null is in like between union all distinct case when then else end exists primary key foreign references index view with asc desc count sum avg min max",
        "--", "/*" to "*/", true),
    HTML("HTML", Family.MARKUP, "html htm xhtml"),
    XML("XML", Family.MARKUP, "xml xsl xslt svg plist xsd wsdl"),
    CSS("CSS", Family.CSS, "css", "", null, "/*" to "*/"),
    SCSS("SCSS", Family.CSS, "scss sass", "", null, "/*" to "*/"),
    LESS("Less", Family.CSS, "less", "", null, "/*" to "*/"),
    JSON("JSON", Family.JSON, "json jsonc json5"),
    YAML("YAML", Family.GENERIC, "yaml yml",
        "true false null yes no on off",
        "#"),
    TOML("TOML", Family.GENERIC, "toml",
        "true false",
        "#"),
    INI("INI", Family.GENERIC, "ini cfg conf properties env",
        "true false yes no on off",
        "#|;"),
    MARKDOWN("Markdown", Family.MARKDOWN, "md markdown mdx"),
    DOCKERFILE("Dockerfile", Family.GENERIC, "dockerfile",
        "FROM RUN CMD LABEL MAINTAINER EXPOSE ENV ADD COPY ENTRYPOINT VOLUME USER WORKDIR ARG ONBUILD STOPSIGNAL HEALTHCHECK SHELL AS",
        "#", null, true),
    MAKEFILE("Makefile", Family.GENERIC, "mk make",
        "ifeq ifneq ifdef ifndef else endif include define endef export unexport override",
        "#", null, true),
    CMAKE("CMake", Family.GENERIC, "cmake",
        "cmake_minimum_required project add_executable add_library target_link_libraries include_directories set if elseif else endif foreach endforeach function endfunction macro endmacro option find_package install",
        "#"),
    GRADLE("Gradle", Family.GENERIC, "gradle",
        "plugins apply dependencies repositories implementation api compileOnly runtimeOnly testImplementation android buildTypes defaultConfig signingConfigs compileSdk minSdk targetSdk versionCode versionName namespace",
        "//", "/*" to "*/"),
    NGINX("Nginx", Family.GENERIC, "nginx",
        "http server location upstream listen server_name root index proxy_pass rewrite return include ssl_certificate ssl_certificate_key gzip expires",
        "#", null, true),
    APACHE("Apache", Family.GENERIC, "htaccess",
        "VirtualHost Directory Require AllowOverride RewriteEngine RewriteRule RewriteCond DocumentRoot ServerName ErrorLog CustomLog IfModule",
        "#", null, true),
    PROTOBUF("Protobuf", Family.GENERIC, "proto",
        "syntax package import option message enum service rpc returns repeated optional required oneof map reserved extend extensions",
        "//", "/*" to "*/"),
    GRAPHQL("GraphQL", Family.GENERIC, "graphql gql",
        "query mutation subscription fragment type interface union enum input scalar schema extend directive implements on",
        "#"),
    SOLIDITY("Solidity", Family.GENERIC, "sol",
        "pragma solidity contract interface library function modifier event error struct enum mapping address bool string bytes uint uint256 int int256 public private internal external pure view payable memory storage calldata returns return if else for while do break continue try catch new delete import is using constructor emit revert require assert",
        "//", "/*" to "*/"),
    VERILOG("Verilog", Family.GENERIC, "v sv svh",
        "module endmodule input output inout wire reg logic always initial begin end if else case endcase for while repeat function task assign parameter localparam generate endgenerate posedge negedge",
        "//", "/*" to "*/"),
    VHDL("VHDL", Family.GENERIC, "vhd vhdl",
        "library use entity is port map architecture of begin end process if then else elsif case when signal constant variable in out inout generic component function procedure package body",
        "--", null, true),
    ASSEMBLY("Assembly", Family.GENERIC, "asm s",
        "section global extern mov add sub mul div inc dec and or xor not shl shr push pop call ret jmp je jne jz jnz cmp test lea int syscall",
        ";"),
    FORTRAN("Fortran", Family.GENERIC, "f f90 f95 f03 f08 for",
        "program end subroutine function module contains implicit none integer real double precision complex character logical dimension parameter allocatable allocate deallocate if then else endif do enddo select case call print write read open close stop return",
        "!", null, true),
    COBOL("COBOL", Family.GENERIC, "cob cbl cpy",
        "IDENTIFICATION DIVISION PROGRAM-ID ENVIRONMENT DATA WORKING-STORAGE PROCEDURE DIVISION SECTION PERFORM MOVE TO DISPLAY ACCEPT IF ELSE END-IF EVALUATE WHEN END-EVALUATE LOOP END-PERFORM STOP RUN PIC VALUE",
        "*>", null, true, true),
    ADA("Ada", Family.GENERIC, "adb ads",
        "abort abs abstract accept access aliased all and array at begin body case constant declare delay delta digits do else elsif end entry exception exit for function generic goto if in interface is limited loop mod new not null of or others out overriding package pragma private procedure protected raise range record rem renames requeue return reverse select separate some subtype synchronized tagged task terminate then type until use when while with xor",
        "--", null, true),
    PROLOG("Prolog", Family.GENERIC, "pro prolog",
        "is not and or fail true false assert retract findall forall write writeln nl",
        "%", "/*" to "*/"),
    CRYSTAL("Crystal", Family.GENERIC, "cr",
        "abstract alias annotation as asm begin break case class def do else elsif end ensure enum extend false for fun if in include instance_sizeof is lib macro module next nil of out pointerof private protected require rescue return select self sizeof struct super then true try type typeof uninitialized union unless until verbatim when while with yield",
        "#"),
    NIM("Nim", Family.GENERIC, "nim nims nimble",
        "addr and as asm bind block break case cast concept const continue converter defer discard distinct div do elif else end enum except export finally for from func if import in include interface is isnot iterator let macro method mixin mod nil not notin object of or out proc ptr raise ref return shl shr static template try tuple type using var when while xor yield",
        "#", "#[" to "]#"),
    ZIG("Zig", Family.GENERIC, "zig",
        "addrspace align allowzero and anyframe anytype asm async await break callconv catch comptime const continue defer else enum errdefer error export extern fn for if inline noalias noinline nosuspend opaque or orelse packed pub resume return linksection struct suspend switch test threadlocal try union unreachable usingnamespace var volatile while",
        "//"),
    LATEX("LaTeX", Family.GENERIC, "tex sty",
        "documentclass usepackage begin end section subsection subsubsection paragraph chapter part label ref cite item itemize enumerate figure table equation align",
        "%"),
    RACKET("Racket", Family.GENERIC, "rkt",
        "define define-syntax lambda if cond case let let* letrec begin do set! quote quasiquote unquote require provide module struct match when unless for for/list and or not",
        ";"),
    ELM("Elm", Family.GENERIC, "elm",
        "module import exposing as type alias if then else case of let in port effect where true false",
        "--", "{-" to "-}"),
    TERRAFORM("Terraform", Family.GENERIC, "tf tfvars",
        "resource data variable output module provider terraform locals for_each count depends_on lifecycle dynamic",
        "#|//", "/*" to "*/", true),
    APEX("Apex", Family.GENERIC, "cls trigger",
        "abstract break case catch class continue default delete do else end enum extends false final finally for if implements insert instanceof interface new null override private protected public return static super switch testmethod throw transient trigger true try undelete update upsert virtual void when while",
        "//", "/*" to "*/"),
    PLAIN("Plain", Family.GENERIC, "", "", null);

    enum class Family {
        GENERIC,
        JSON,
        MARKUP,
        CSS,
        MARKDOWN
    }

    val keywordSet: Set<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (keywordSource.isBlank()) emptySet()
        else keywordSource.split(' ').filter { it.isNotBlank() }.toHashSet()
    }

    private val keywordSetLower: Set<String> by lazy(LazyThreadSafetyMode.NONE) {
        if (!caseInsensitive) emptySet() else keywordSet.mapTo(HashSet(keywordSet.size)) { it.lowercase() }
    }

    val lineComments: List<String> by lazy(LazyThreadSafetyMode.NONE) {
        lineCommentSource?.split('|')?.filter { it.isNotEmpty() } ?: emptyList()
    }

    val blockCommentStart: String? get() = blockComment?.first
    val blockCommentEnd: String? get() = blockComment?.second

    fun isKeyword(word: String): Boolean {
        return if (caseInsensitive) word.lowercase() in keywordSetLower else word in keywordSet
    }

    companion object {
        private val byExtension: Map<String, CodeLanguage> by lazy(LazyThreadSafetyMode.NONE) {
            val map = HashMap<String, CodeLanguage>(160)
            for (language in entries) {
                for (extension in language.extensions.split(' ')) {
                    if (extension.isNotBlank() && !map.containsKey(extension)) {
                        map[extension] = language
                    }
                }
            }
            map
        }

        private val specialNames: Map<String, CodeLanguage> = mapOf(
            "dockerfile" to DOCKERFILE,
            "makefile" to MAKEFILE,
            "gnumakefile" to MAKEFILE,
            "cmakelists.txt" to CMAKE,
            "build.gradle" to GRADLE,
            "settings.gradle" to GRADLE,
            "build.gradle.kts" to KOTLIN,
            "settings.gradle.kts" to KOTLIN,
            "pom.xml" to XML,
            "package.json" to JSON,
            "tsconfig.json" to JSON,
            "nginx.conf" to NGINX,
            "httpd.conf" to APACHE,
            ".htaccess" to APACHE,
            "gemfile" to RUBY,
            "rakefile" to RUBY,
            "vagrantfile" to RUBY,
            "jenkinsfile" to GROOVY,
            ".bashrc" to SHELL,
            ".zshrc" to SHELL,
            ".profile" to SHELL,
            "gradlew" to SHELL,
            "go.mod" to GO,
            "cargo.toml" to TOML,
            "pyproject.toml" to TOML,
            ".env" to INI,
            "meson.build" to PYTHON,
            "go.sum" to PLAIN
        )

        fun detect(fileName: String, content: String, forceContent: Boolean = false): CodeLanguage {
            val lowerName = fileName.substringAfterLast('/').lowercase()
            if (!forceContent) {
                specialNames[lowerName]?.let { return it }
                if (lowerName.startsWith("dockerfile")) return DOCKERFILE
                if (lowerName.startsWith("makefile")) return MAKEFILE
                if (lowerName.endsWith(".service")) return INI
                val extension = lowerName.substringAfterLast('.', "")
                byExtension[extension]?.let { return resolveAmbiguous(it, content) }
            }
            return detectFromContent(content)
        }

        private fun resolveAmbiguous(language: CodeLanguage, content: String): CodeLanguage {
            val sample = content.take(30_000)
            val lower = sample.lowercase()
            return when (language) {
                MATLAB -> if (lower.contains("@interface") || lower.contains("#import") ||
                    lower.contains("@implementation") || lower.contains("nsstring")) OBJC else MATLAB
                C -> if (lower.contains("std::") || lower.contains("template<") ||
                    lower.contains("namespace ") || lower.contains("class ")) CPP else C
                PERL -> if (lower.trimStart().startsWith(":-") || lower.contains(":- module")) PROLOG else PERL
                INI -> when {
                    lower.contains("<virtualhost") -> APACHE
                    lower.contains("server {") || lower.contains("http {") || lower.contains("location /") -> NGINX
                    else -> INI
                }
                APEX -> if (lower.contains("\\documentclass") || lower.contains("\\providesclass")) LATEX else APEX
                NGINX -> NGINX
                else -> language
            }
        }

        private fun detectFromContent(content: String): CodeLanguage {
            if (content.isBlank()) return PLAIN
            val sample = content.take(30_000)
            val trimmed = sample.trimStart()
            val lower = sample.lowercase()

            val shebang = trimmed.lineSequence().firstOrNull()?.lowercase()
            if (shebang?.startsWith("#!") == true) {
                return when {
                    shebang.contains("python") -> PYTHON
                    shebang.contains("node") || shebang.contains("deno") || shebang.contains("bun") -> JAVASCRIPT
                    shebang.contains("bash") || shebang.contains("zsh") || shebang.contains("sh") -> SHELL
                    shebang.contains("ruby") -> RUBY
                    shebang.contains("perl") -> PERL
                    shebang.contains("php") -> PHP
                    shebang.contains("lua") -> LUA
                    shebang.contains("rscript") -> R
                    else -> PLAIN
                }
            }

            return when {
                trimmed.startsWith("<?php") -> PHP
                trimmed.startsWith("<?xml") -> XML
                lower.startsWith("<!doctype html") || lower.contains("<html") -> HTML
                lower.contains("\\documentclass") || lower.contains("\\begin{document}") -> LATEX
                lower.contains("pragma solidity") -> SOLIDITY
                lower.contains("syntax = \"proto") -> PROTOBUF
                lower.contains("identification division") -> COBOL
                lower.contains("program-id.") -> COBOL
                lower.contains("cmake_minimum_required") || lower.contains("project(") -> CMAKE
                lower.contains("section .text") || lower.contains("global _start") ||
                    lower.contains("mov eax") || lower.contains("mov rax") -> ASSEMBLY
                lower.contains("resource \"") && lower.contains("terraform") -> TERRAFORM
                lower.contains("defmodule ") -> ELIXIR
                lower.contains("(ns ") || lower.contains("(defn ") -> CLOJURE
                lower.contains("(defun ") || lower.contains("(define ") -> LISP
                lower.contains("-module(") -> ERLANG
                lower.contains(":- module") -> PROLOG
                lower.contains("library ieee") && lower.contains("entity ") -> VHDL
                lower.contains("module ") && lower.contains("endmodule") -> VERILOG
                lower.contains("program ") && lower.contains("end program") -> FORTRAN
                lower.contains("procedure ") && lower.contains(" end ") && lower.contains("begin") -> ADA
                lower.contains("using system") || lower.contains("console.") -> CSHARP
                lower.contains("#import ") || lower.contains("@interface") -> OBJC
                lower.contains("import java") || lower.contains("system.out") -> JAVA
                lower.contains("public class ") && lower.contains(";") -> JAVA
                lower.contains("fun ") && lower.contains("val ") -> KOTLIN
                lower.contains("import uikit") || lower.contains("import swiftui") -> SWIFT
                lower.contains("package main") && lower.contains("func ") -> GO
                lower.contains("fn ") && (lower.contains("let mut ") || lower.contains("println!")) -> RUST
                lower.contains("using strict") || lower.contains(" my $") -> PERL
                lower.contains("<?") -> PHP
                lower.contains("def ") && lower.contains("end") && !lower.contains("end;") -> RUBY
                lower.contains("def ") && lower.contains(":") -> PYTHON
                lower.contains("function ") && lower.contains("$") -> PHP
                lower.contains("function ") && (lower.contains("end") || lower.contains("%")) -> MATLAB
                lower.contains("<-") && lower.contains("function") -> R
                lower.contains("ggplot") || lower.contains("library(") -> R
                lower.contains("local function") || (lower.contains("function ") && lower.contains("end")) -> LUA
                lower.contains("select ") && lower.contains("from ") -> SQL
                lower.contains("#include") -> if (lower.contains("std::") || lower.contains("class ")) CPP else C
                lower.contains("console.log") || lower.contains("=>") || lower.contains("document.") -> JAVASCRIPT
                lower.contains("interface ") && (lower.contains(": string") || lower.contains(": number")) -> TYPESCRIPT
                lower.contains("def ") && lower.contains("proc ") -> CRYSTAL
                lower.contains("func ") && lower.contains("var ") -> NIM
                lower.contains("fn ") && lower.contains("const ") -> ZIG
                lower.contains("module ") && lower.contains("where") -> HASKELL
                lower.contains("object ") && lower.contains("def ") -> SCALA
                lower.contains("println(") && lower.contains("void main()") -> DART
                lower.contains("plugins {") && lower.contains("dependencies {") -> GRADLE
                lower.contains("from ") && lower.contains("run ") -> DOCKERFILE
                trimmed.startsWith("{") || trimmed.startsWith("[") -> if (looksLikeJson(trimmed)) JSON else PLAIN
                else -> PLAIN
            }
        }

        private fun looksLikeJson(text: String): Boolean {
            if (text.length < 2) return false
            val first = text.first()
            val last = text.lastOrNull { !it.isWhitespace() } ?: return false
            if ((first == '{' && last != '}') || (first == '[' && last != ']')) return false
            if (text.contains("=>") || text.contains("function ") || text.contains("console.")) return false
            return text.contains("\":") || text.contains("\" :") || text.startsWith("[]") || text.startsWith("{}")
        }
    }
}
