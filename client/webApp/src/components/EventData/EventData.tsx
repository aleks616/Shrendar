import React,{useEffect,useState} from "react"
import {EventClient,EventWikiDto} from "sharedLogic"
import {Navigate,useParams} from "react-router-dom"
import {Heading,Link,Skeleton} from "@heroui/react"
import {TranslatedDescription} from "../TranslatedDescription/TranslatedDescription.tsx"
import {PencilIcon} from "@heroicons/react/24/outline"

export function EventData({strings}: { strings: Record<string,string> }){
    const [event,setEvent]=useState<EventWikiDto | null>(new EventWikiDto())
    const [isLoading,setIsLoading]=useState(true)

    const translate=(key: string) => strings[key]??key
    const params=useParams()
    const eventIdParam=parseInt(params.event?params.event:"0")

    useEffect(() => {
        const fetchData=async () => {
            setIsLoading(true)
            if(eventIdParam==null) return
            const eventData=await EventClient.getInstance().getEventData(eventIdParam)
            if(eventData!=null){
                setEvent(eventData)
            }
            else{
                setEvent(null)
            }
            setIsLoading(false)
        }
        fetchData()
    },[eventIdParam])

    if(isLoading){
        return (
            <div className={"flex flex-col gap-4 w-5xl mx-3 skeleton--shimmer"}>
                <header className={"flex items-center gap-2"}>
                    <Skeleton animationType={"none"} className={"h-10 w-64 rounded-lg"}/>
                </header>
                <main className={"w-full min-h-32 flex flex-col gap-4"}>
                    <section className={"min-h-24 flex flex-col gap-2"}>
                        <Skeleton animationType={"none"} className={"h-4 w-1/3 rounded-md"}/>
                        <Skeleton animationType={"none"} className={"h-4 w-1/2 rounded-md"}/>
                        <Skeleton animationType={"none"} className={"h-4 w-1/4 rounded-md"}/>
                    </section>
                    <div className={"flex flex-col gap-2"}>
                        <Skeleton animationType={"none"} className={"h-72 w-full rounded-lg"}/>
                    </div>
                </main>
            </div>
        )
    }

    if(event==null){
        return <Navigate to="/404"/>
    }

    return (
        <div className={"flex flex-col gap-4 w-5xl mx-3"}>
            <header className={"flex gap-4 items-center"}>
                <Heading level={1}>{event.name}</Heading>
                <Link href={`/event/${event.id}/edit`}><PencilIcon className="h-5 w-5"/></Link>
            </header>
            <main className={"w-full min-h-32 gap-4"}>
                    <section className={"min-h-24"}>
                        <p>
                            <span className={"text-muted"}>{translate("band")}: </span>
                            <Link href={`../band/${event.bandId}`}>{event.bandName??"-"}</Link>
                        </p>
                        <p>
                            <span className={"text-muted"}>{translate("date")}: </span>
                            {event.date?event.date.toString():"-"}
                            <span className={"text-muted"}> {translate("anniversary_in")} </span>
                            {event.daysTillAnniversary?event.daysTillAnniversary:"-"}
                            <span> {translate("days")}</span>
                        </p>
                        <p>
                            <span className={"text-muted"}>{translate("years_since")}: </span>
                            {event.yearsSince??"-"}
                        </p>
                    </section>
                    <TranslatedDescription
                        description={event.description??""}
                        translateDescription={() => {
                        }}
                    />
            </main>
        </div>
    )
}