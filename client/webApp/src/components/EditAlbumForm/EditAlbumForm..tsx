import React,{useEffect,useState} from "react"
import {Navigate,useParams} from "react-router-dom"
import {Button,DateValue,Form,Heading,Input,Label,Spinner,TextArea,TextField} from "@heroui/react"
import {Album,AlbumAddDto,AlbumClient,Nullable} from "sharedLogic"
import {CalendarDate,parseDate} from "@internationalized/date"
import {AlbumImportancePicker} from "../AlbumImportancePicker/AlbumImportancePicker.tsx"
import {AlbumTypePicker} from "../AlbumTypePicker/AlbumTypePicker.tsx"
import {CalendarDateField} from "../CalendarDateField/CalendarDateField.tsx"
import {BandPicker} from "../BandPicker/BandPicker.tsx"
import {GenrePicker} from "../GenrePicker/GenrePicker.tsx"
import {ImageField} from "../ImageField/ImageField.tsx"

type AlbumEdits={
    band?: { id: number,name?: Nullable<string>,formedYear?: Nullable<number> }
    title?: string
    releaseDate?: DateValue | null
    albumType?: string
    importance?: number
    description?: string
    genre?: string
    artworkUrl?: string
}

export function EditAlbumForm({strings}: { strings: Record<string,string> }){
    const translate=(key: string) => strings[key]??key
    const params=useParams()
    const albumIdParam=BigInt(params.id?params.id:"0")
    const [album,setAlbum]=useState<Album>(new Album())
    const [isLoading,setIsLoading]=useState(true)
    const [edits,setEdits]=useState<AlbumEdits>({})
    const [resultText,setResultText]=useState("")

    const edit=(changes: AlbumEdits) => setEdits(previous => ({...previous,...changes}))

    const token=localStorage.getItem("token")
    if(token==null){
        return <Navigate to={"/404"}/>
    }

    useEffect(() => {
        const fetchData=async () => {
            setIsLoading(true)
            if(albumIdParam==null) return
            const albumData=await AlbumClient.getInstance().getAlbum(albumIdParam)
            if(albumData!=null){
                setAlbum(albumData)
            }
            setIsLoading(false)
        }
        fetchData()
    },[albumIdParam])

    const original: AlbumEdits={
        band: album.band??undefined,
        title: album.title??"",
        releaseDate: album.releaseDate!=null?parseDate(album.releaseDate):null,
        albumType: album.type?.toLowerCase(),
        importance: album.importance??0,
        description: album.description??"",
        genre: album.genre?.id as unknown as string | undefined,
        artworkUrl: album.artworkUrl??""
    }

    const minReleaseDate=(formedYear: Nullable<number> | undefined) => {
        if(formedYear!=null)
            return new CalendarDate(formedYear,1,1)
        else return null
    }
    const today=new Date()
    const maxReleaseDate=new CalendarDate(today.getFullYear()+1,today.getMonth()+1,today.getDate())

    const submit=async () => {
        const date=edits.releaseDate as CalendarDate
        const newAlbum=new AlbumAddDto(
            albumIdParam,
            edits.band?.id??album.band!!.id,
            edits.title??album.title,
            date?.toString()??album.releaseDate,
            edits.albumType?.toUpperCase()??album.type,
            edits.description??album.description,
            edits.genre!=null?parseInt(edits.genre):album.genre!!.id,
            edits.importance??album.importance,
            edits.artworkUrl??album.artworkUrl
        )
        const result=await AlbumClient.getInstance().editAlbum(newAlbum,token)
        setResultText(result)
        console.log(result)
    }

    const revert=(key: keyof AlbumEdits) => setEdits(previous => {
        const remaining={...previous}
        delete remaining[key]
        return remaining
    })

    const column=(values: AlbumEdits,isNew: boolean) => {
        const fieldBorder="[&_input]:border [&_input]:border-(--field-border) "
            +"[&_textarea]:border [&_textarea]:border-(--field-border) "
            +"[&_button[aria-haspopup=listbox]]:border [&_button[aria-haspopup=listbox]]:border-(--field-border) "
            +"[&_[role=group]:not(:has(input[role=combobox]))]:border [&_[role=group]:not(:has(input[role=combobox]))]:border-(--field-border) "
            +"[&_img]:border [&_img]:border-(--field-border) "
            +"[&_div.h-72]:border-(--field-border) "
        const field=(key: keyof AlbumEdits,children: React.ReactNode,buttonClass="mt-6") => (
            <div className={"flex flex-row items-start gap-4"+(isNew&&edits[key]===undefined?" invisible":"")}>
                <div className={"flex flex-col gap-1 w-full "+fieldBorder+(isNew?"[--field-border:var(--color-success)]":"[--field-border:transparent]")}>
                    {children}
                </div>
                {isNew&&
                    <Button className={buttonClass} variant={"secondary"} onPress={() => revert(key)}>Revert</Button>}
            </div>
        )
        return (
            <section className={"flex flex-col gap-4 min-w-md"}>
                <Heading level={3}>{isNew?"New data":"Current data"}</Heading>

                <TextField isDisabled className={isNew?"invisible":""} name={"id"} type={"number"}
                           value={album.id.toString()}>
                    <Label>Album id</Label>
                    <Input/>
                </TextField>

                {field("band",
                    <BandPicker
                        key={edits.band?.id}
                        bandId={values.band?.id??null}
                        onChange={band => edit({band})}
                        strings={strings}
                        value={values.band?.name??undefined}
                    />
                )}

                {field("title",
                    <TextField name={"title"} type={"text"} value={values.title??""}
                               onChange={title => edit({title})}>
                        <Label>{translate("album_title")}</Label>
                        <Input/>
                    </TextField>
                )}

                {field("releaseDate",
                    <CalendarDateField
                        className={"min-w-md"}
                        isDisabled={values.band==null}
                        minValue={minReleaseDate(values.band?.formedYear)}
                        maxValue={maxReleaseDate}
                        value={values.releaseDate??null}
                        onChange={releaseDate => edit({releaseDate})}
                        label={translate("release_date")}
                        fieldError={translate("invalid_date")}
                        description={null}
                    />
                )}

                {field("albumType",
                    <AlbumTypePicker
                        albumType={values.albumType??null}
                        importance={values.importance??0}
                        onAlbumTypeChange={albumType => edit({albumType})}
                        onImportanceChange={importance => edit({importance})}
                        strings={strings}
                    />
                )}

                {field("importance",
                    <AlbumImportancePicker
                        albumType={values.albumType??null}
                        importance={values.importance??0}
                        onChange={importance => edit({importance})}
                        strings={strings}
                    />
                )}

                {field("description",<>
                    <Label>{translate("description")}</Label>
                    <TextArea
                        className={"min-w-md min-h-32"}
                        value={values.description??""}
                        placeholder={translate("enter_album_description")}
                        onChange={e => edit({description: e.target.value})}
                        aria-label="album description"
                    />
                </>,"")}

                {field("genre",
                    <GenrePicker genre={values.genre??null} onChange={genre => edit({genre})} strings={strings}/>
                )}

                {field("artworkUrl",
                    <ImageField
                        imageUrl={values.artworkUrl??""}
                        onChange={imageUrl => edit({artworkUrl: imageUrl})}
                        placeholder={translate("enter_image_url")}
                        description={translate("album_artwork_url_info")}
                        strings={strings}
                    />,"")}
            </section>
        )
    }

    if(isLoading){
        return (
            <div className="flex justify-center items-center p-8">
                <Spinner size="lg" color="accent"/>
            </div>
        )
    }

    return (
        <div className={"w-9/12 flex flex-col gap-4"}>
            <Heading level={1} className={"text-center"}>Edit album data</Heading>
            <Form>
                <div className={"w-full flex flex-row justify-center gap-20"}>
                    {column(original,false)}
                    {column({...original,...edits},true)}
                </div>

                <div className={"my-4 lg:flex items-center justify-center"}>
                    <Button className={"min-w-48"} onPress={submit}>Confirm changes</Button>
                </div>
                <p>{translate(resultText)}</p>
            </Form>
        </div>

    )
}